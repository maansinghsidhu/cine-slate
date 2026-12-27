package com.northfield.cineslate.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.BuildConfig
import com.northfield.cineslate.R
import com.northfield.cineslate.data.billing.EntitlementState
import com.northfield.cineslate.data.cloud.CloudAuthState
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.preferences.ThemePreference
import com.northfield.cineslate.data.preferences.UserPrefsSnapshot

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun StudioProSyncSheet(
    entitlement: EntitlementState,
    userPrefs: UserPrefsSnapshot,
    cloudAuthState: CloudAuthState,
    productions: List<ProductionEntity>,
    activeProductionId: Long,
    onDismiss: () -> Unit,
    onSelectProduction: (Long) -> Unit,
    onLaunchPurchase: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticClapChange: (Boolean) -> Unit,
    onTorchSyncChange: (Boolean) -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: (String) -> Unit,
) {
    val context = LocalContext.current
    var showImportBox by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onTorchSyncChange(granted)
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StudioTierHeaderSection(
                entitlement = entitlement,
                proPreviewEnabled = entitlement.isPreviewMode,
                onLaunchPurchase = onLaunchPurchase,
                onRestorePurchases = onRestorePurchases,
                onToggleProPreview = onToggleProPreview,
            )

            HorizontalDivider()

            StudioCloudSyncSection(
                cloudAuthState = cloudAuthState,
                lastSyncLabel = userPrefs.lastSyncLabel,
                onSignInGoogle = onSignInGoogle,
                onSignOutCloud = onSignOutCloud,
                onSyncNow = onSyncNow,
            )

            HorizontalDivider()

            StudioBackupsSection(
                productions = productions,
                activeProductionId = activeProductionId,
                showImportBox = showImportBox,
                importJsonText = importJsonText,
                onSelectProduction = onSelectProduction,
                onExportBackupJson = onExportBackupJson,
                onToggleImportBox = { showImportBox = !showImportBox },
                onImportJsonChange = { importJsonText = it },
                onRestoreBackup = {
                    onImportBackupJson(importJsonText)
                    showImportBox = false
                    importJsonText = ""
                },
            )

            HorizontalDivider()

            StudioHardwareSection(
                userPrefs = userPrefs,
                onThemeChange = onThemeChange,
                onDynamicColorChange = onDynamicColorChange,
                onHapticClapChange = onHapticClapChange,
                onRequestTorchEnable = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                onDisableTorch = { onTorchSyncChange(false) },
                onOpenPrivacyPolicy = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
            )
        }
    }
}

@Composable
private fun StudioTierHeaderSection(
    entitlement: EntitlementState,
    proPreviewEnabled: Boolean,
    onLaunchPurchase: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.studio_title), style = MaterialTheme.typography.headlineSmall)
        Surface(
            color = if (entitlement.isPro) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = stringResource(if (entitlement.isPro) R.string.tier_pro else R.string.tier_free),
                style = MaterialTheme.typography.labelLarge,
                color = if (entitlement.isPro) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }

    if (entitlement.isPendingPurchase) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Text(
                text = stringResource(R.string.billing_pending_notice),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
            )
        }
    }

    Text(
        text = entitlement.statusMessage,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    entitlement.offers.forEach { offer ->
        StudioOfferCard(
            offer = offer,
            isPlayPurchased = entitlement.isPlayPurchased,
            onLaunchPurchase = onLaunchPurchase,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(onClick = onRestorePurchases) {
            Text(stringResource(R.string.action_restore_purchases))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.label_test_pro_preview), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = proPreviewEnabled,
                onCheckedChange = onToggleProPreview,
                modifier = Modifier.testTag("pro_preview_toggle"),
            )
        }
    }
}

@Composable
private fun StudioOfferCard(
    offer: com.northfield.cineslate.data.billing.ProOfferDisplay,
    isPlayPurchased: Boolean,
    onLaunchPurchase: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (offer.isBestValue) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(
            width = if (offer.isBestValue) 2.dp else 1.dp,
            color = if (offer.isBestValue) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (offer.isBestValue) "${offer.title} · BEST VALUE" else offer.title,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${offer.formattedPrice} ${offer.cadenceLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Button(
                onClick = { onLaunchPurchase(offer.productId) },
                enabled = !isPlayPurchased,
            ) {
                Text(
                    stringResource(
                        if (isPlayPurchased) R.string.action_owned else R.string.action_upgrade,
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioCloudSyncSection(
    cloudAuthState: CloudAuthState,
    lastSyncLabel: String,
    onSignInGoogle: () -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Text("Optional Cloud Sync (${cloudAuthState.databaseId})", style = MaterialTheme.typography.titleMedium)
    Text(
        text = if (!cloudAuthState.isFirebaseProvisioned) {
            stringResource(R.string.cloud_offline_notice)
        } else if (cloudAuthState.isSignedIn) {
            "Signed in: ${cloudAuthState.email ?: cloudAuthState.uid} · Tenant ${cloudAuthState.tenantId}"
        } else {
            stringResource(R.string.cloud_optional_notice)
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cloudAuthState.isSignedIn) {
            Button(onClick = onSyncNow) { Text(stringResource(R.string.action_sync_now)) }
            OutlinedButton(onClick = onSignOutCloud) { Text(stringResource(R.string.action_sign_out)) }
        } else {
            OutlinedButton(onClick = onSignInGoogle) { Text(stringResource(R.string.action_sign_in_google)) }
        }
    }
    Text(
        text = "Status: $lastSyncLabel",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioBackupsSection(
    productions: List<ProductionEntity>,
    activeProductionId: Long,
    showImportBox: Boolean,
    importJsonText: String,
    onSelectProduction: (Long) -> Unit,
    onExportBackupJson: () -> Unit,
    onToggleImportBox: () -> Unit,
    onImportJsonChange: (String) -> Unit,
    onRestoreBackup: () -> Unit,
) {
    Text(stringResource(R.string.section_productions_backups), style = MaterialTheme.typography.titleMedium)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        productions.forEach { prod ->
            FilterChip(
                selected = prod.id == activeProductionId,
                onClick = { onSelectProduction(prod.id) },
                label = { Text(prod.title) },
            )
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = onExportBackupJson) { Text(stringResource(R.string.action_export_json)) }
        OutlinedButton(onClick = onToggleImportBox) {
            Text(stringResource(R.string.action_import_json))
        }
    }
    if (showImportBox) {
        OutlinedTextField(
            value = importJsonText,
            onValueChange = onImportJsonChange,
            label = { Text(stringResource(R.string.field_import_json)) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onRestoreBackup) {
            Text(stringResource(R.string.action_restore_shoot))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioHardwareSection(
    userPrefs: UserPrefsSnapshot,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticClapChange: (Boolean) -> Unit,
    onRequestTorchEnable: () -> Unit,
    onDisableTorch: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    Text(stringResource(R.string.section_monitor_hardware), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemePreference.entries.forEach { pref ->
            FilterChip(
                selected = userPrefs.themePreference == pref,
                onClick = { onThemeChange(pref) },
                label = { Text(pref.label) },
            )
        }
    }
    SettingSwitchRow(
        label = stringResource(R.string.pref_dynamic_color),
        checked = userPrefs.useDynamicColor,
        onCheckedChange = onDynamicColorChange,
    )
    SettingSwitchRow(
        label = stringResource(R.string.pref_haptic_clap),
        checked = userPrefs.hapticClapEnabled,
        onCheckedChange = onHapticClapChange,
    )
    SettingSwitchRow(
        label = stringResource(R.string.pref_torch_sync),
        checked = userPrefs.torchSyncEnabled,
        onCheckedChange = { wantEnable ->
            if (wantEnable) onRequestTorchEnable() else onDisableTorch()
        },
    )
    TextButton(onClick = onOpenPrivacyPolicy) {
        Text(stringResource(R.string.privacy_policy_label))
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
