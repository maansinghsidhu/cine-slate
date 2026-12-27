package com.northfield.cineslate.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

object BillingProductIds {
    const val PRO_MONTHLY = "cineslate_pro_monthly"
    const val PRO_YEARLY = "cineslate_pro_yearly"
    const val PRO_LIFETIME = "cineslate_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

data class ProOfferDisplay(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val cadenceLabel: String,
    val isBestValue: Boolean,
    val isLifetime: Boolean,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val isPlayPurchased: Boolean = false,
    val isPreviewMode: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val billingConnected: Boolean = false,
    val activeProductId: String? = null,
    val statusMessage: String = "Offline Free tier active",
    val offers: List<ProOfferDisplay> = defaultFallbackOffers(),
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO

    companion object {
        fun defaultFallbackOffers(): List<ProOfferDisplay> = listOf(
            ProOfferDisplay(
                productId = BillingProductIds.PRO_YEARLY,
                title = "CineSlate Pro Annual",
                formattedPrice = "$39.99",
                cadenceLabel = "/ year (Save 44%)",
                isBestValue = true,
                isLifetime = false,
            ),
            ProOfferDisplay(
                productId = BillingProductIds.PRO_MONTHLY,
                title = "CineSlate Pro Monthly",
                formattedPrice = "$5.99",
                cadenceLabel = "/ month",
                isBestValue = false,
                isLifetime = false,
            ),
            ProOfferDisplay(
                productId = BillingProductIds.PRO_LIFETIME,
                title = "CineSlate Pro Lifetime",
                formattedPrice = "$69.99",
                cadenceLabel = "one-time unlock",
                isBestValue = false,
                isLifetime = true,
            ),
        )
    }
}

object EntitlementPolicy {
    fun resolveTier(
        hasVerifiedPurchase: Boolean,
        hasPendingPurchase: Boolean,
        previewEnabled: Boolean,
    ): AppTier {
        return when {
            hasVerifiedPurchase -> AppTier.PRO
            hasPendingPurchase -> AppTier.FREE
            previewEnabled -> AppTier.PRO
            else -> AppTier.FREE
        }
    }
}

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    fun start()
    fun refreshPurchases()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, productId: String)
    fun setProPreviewEnabled(enabled: Boolean)
}

class PlayBillingEntitlementManager(
    context: Context,
    initialPreviewEnabled: Boolean = false,
) : EntitlementRepository, PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(
        EntitlementState(
            tier = EntitlementPolicy.resolveTier(
                hasVerifiedPurchase = false,
                hasPendingPurchase = false,
                previewEnabled = initialPreviewEnabled,
            ),
            isPreviewMode = initialPreviewEnabled,
        ),
    )
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()
    private var verifiedPlayPurchase = false
    private var pendingPurchase = false
    private var previewEnabled = initialPreviewEnabled
    private var activeSku: String? = null

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    override fun start() {
        connectIfNeeded()
    }

    private fun connectIfNeeded() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(billingConnected = true) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    billingConnected = false,
                                    statusMessage = "Play Billing offline (${result.debugMessage.ifBlank { "unavailable" }})",
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(billingConnected = false) }
                    }
                },
            )
        }.onFailure {
            _state.update {
                it.copy(
                    billingConnected = false,
                    statusMessage = "Offline mode — Play Store unavailable",
                )
            }
        }
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectIfNeeded()
            return
        }
        queryOwnedPurchases(userInitiatedRestore = false)
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play to restore purchases...") }
            connectIfNeeded()
            return
        }
        queryOwnedPurchases(userInitiatedRestore = true)
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsCache[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Play Store catalog unavailable offline. Enable Test Pro Preview below to evaluate Pro tools.",
                )
            }
            connectIfNeeded()
            return
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active Play subscription offer found.") }
                return
            }
            productDetailsParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = "Purchase cancelled or unavailable (${result.responseCode}).")
            }
        }
    }

    override fun setProPreviewEnabled(enabled: Boolean) {
        previewEnabled = enabled
        recomputeState(
            if (enabled) "Test Pro Preview active (offline evaluation)" else "Test Pro Preview disabled",
        )
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchaseList(purchases.orEmpty(), userInitiatedRestore = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing status ${result.responseCode}: ${result.debugMessage}")
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryProducts(BillingProductIds.subscriptionIds, BillingClient.ProductType.SUBS)
        queryProducts(BillingProductIds.inAppIds, BillingClient.ProductType.INAPP)
        queryOwnedPurchases(userInitiatedRestore = false)
    }

    private fun queryProducts(ids: List<String>, productType: String) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = queryResult.productDetailsList
                list.forEach { details ->
                    productDetailsCache[details.productId] = details
                }
                refreshOfferDisplayFromCache()
            }
        }
    }

    private fun refreshOfferDisplayFromCache() {
        val fallback = EntitlementState.defaultFallbackOffers()
        val updated = fallback.map { base ->
            val details = productDetailsCache[base.productId] ?: return@map base
            val price = if (details.productType == BillingClient.ProductType.SUBS) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                    ?: base.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice ?: base.formattedPrice
            }
            base.copy(formattedPrice = price)
        }
        _state.update { it.copy(offers = updated) }
    }

    private fun queryOwnedPurchases(userInitiatedRestore: Boolean) {
        val collected = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsRes, subsPurchases ->
            if (subsRes.responseCode == BillingClient.BillingResponseCode.OK) {
                collected += subsPurchases
            }
            billingClient.queryPurchasesAsync(inAppParams) { inAppRes, inAppPurchases ->
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected += inAppPurchases
                }
                handlePurchaseList(collected, userInitiatedRestore)
            }
        }
    }

    private fun handlePurchaseList(purchases: List<Purchase>, userInitiatedRestore: Boolean) {
        var foundPurchased = false
        var foundPending = false
        var sku: String? = null

        for (purchase in purchases) {
            val matchesCineSlate = purchase.products.any {
                it == BillingProductIds.PRO_MONTHLY ||
                    it == BillingProductIds.PRO_YEARLY ||
                    it == BillingProductIds.PRO_LIFETIME
            }
            if (!matchesCineSlate) continue

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPurchased = true
                    sku = purchase.products.firstOrNull()
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
            }
        }

        verifiedPlayPurchase = foundPurchased
        pendingPurchase = foundPending && !foundPurchased
        activeSku = sku

        val message = when {
            foundPurchased -> "CineSlate Pro active via Google Play ($sku)"
            foundPending -> "Payment pending confirmation from Google Play"
            userInitiatedRestore -> "No previous CineSlate Pro purchases found on this Google account."
            previewEnabled -> "Test Pro Preview active"
            else -> "Offline Free tier active"
        }
        recomputeState(message)
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { /* Acknowledged asynchronously */ }
    }

    private fun recomputeState(message: String) {
        scope.launch {
            val tier = EntitlementPolicy.resolveTier(
                hasVerifiedPurchase = verifiedPlayPurchase,
                hasPendingPurchase = pendingPurchase,
                previewEnabled = previewEnabled,
            )
            _state.update {
                it.copy(
                    tier = tier,
                    isPlayPurchased = verifiedPlayPurchase,
                    isPreviewMode = previewEnabled && !verifiedPlayPurchase,
                    isPendingPurchase = pendingPurchase,
                    activeProductId = activeSku,
                    statusMessage = message,
                )
            }
        }
    }
}
