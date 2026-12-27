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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.BuildConfig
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
            StudioSheetHeader(isPro = entitlement.isPro)

            ProEntitlementSection(
                entitlement = entitlement,
                proPreviewEnabled = entitlement.isPreviewMode,
                onLaunchPurchase = onLaunchPurchase,
                onRestorePurchases = onRestorePurchases,
                onToggleProPreview = onToggleProPreview,
            )

            HorizontalDivider()

            CloudSyncSection(
                cloudAuthState = cloudAuthState,
                lastSyncLabel = userPrefs.lastSyncLabel,
                onSignInGoogle = onSignInGoogle,
                onSignOutCloud = onSignOutCloud,
                onSyncNow = onSyncNow,
            )

            HorizontalDivider()

            ProductionBackupSection(
                productions = productions,
                activeProductionId = activeProductionId,
                showImportBox = showImportBox,
                importJsonText = importJsonText,
                onSelectProduction = onSelectProduction,
                onExportBackupJson = onExportBackupJson,
                onToggleImportBox = { showImportBox = !showImportBox },
                onImportTextChange = { importJsonText = it },
                onCommitImport = {
                    onImportBackupJson(importJsonText)
                    showImportBox = false
                    importJsonText = ""
                },
            )

            HorizontalDivider()

            HardwarePrefsSection(
                userPrefs = userPrefs,
                onThemeChange = onThemeChange,
                onDynamicColorChange = onDynamicColorChange,
                onHapticClapChange = onHapticClapChange,
                onTorchToggle = { wantEnable ->
                    if (wantEnable) {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    } else {
                        onTorchSyncChange(false)
                    }
                },
                onOpenPrivacy = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
            )
        }
    }
}

@Composable
private fun StudioSheetHeader(isPro: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("CineSlate Studio & Pro", style = MaterialTheme.typography.headlineSmall)
        Surface(
            color = if (isPro) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = if (isPro) "PRO ACTIVE" else "FREE TIER",
                style = MaterialTheme.typography.labelLarge,
                color = if (isPro) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ProEntitlementSection(
    entitlement: EntitlementState,
    proPreviewEnabled: Boolean,
    onLaunchPurchase: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    if (entitlement.isPendingPurchase) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Text(
                text = "Payment pending confirmation from Google Play. Pro tools unlock automatically once settled.",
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
                    enabled = !entitlement.isPlayPurchased,
                ) {
                    Text(if (entitlement.isPlayPurchased) "Owned" else "Upgrade")
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(onClick = onRestorePurchases) {
            Text("Restore Purchases")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Test Pro Preview", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = proPreviewEnabled,
                onCheckedChange = onToggleProPreview,
                modifier = Modifier.testTag("pro_preview_toggle"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncSection(
    cloudAuthState: CloudAuthState,
    lastSyncLabel: String,
    onSignInGoogle: () -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Text("Optional Cloud Sync (${cloudAuthState.databaseId})", style = MaterialTheme.typography.titleMedium)
    Text(
        text = when {
            !cloudAuthState.isFirebaseProvisioned ->
                "Offline local-only build (Firebase config absent in preview CI)."
            cloudAuthState.isSignedIn ->
                "Signed in: ${cloudAuthState.email ?: cloudAuthState.uid} · Tenant ${cloudAuthState.tenantId}"
            else ->
                "Core tools work 100% offline. Sign in optionally to sync Pro shoots across devices."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cloudAuthState.isSignedIn) {
            Button(onClick = onSyncNow) { Text("Sync Shoot Now") }
            OutlinedButton(onClick = onSignOutCloud) { Text("Sign Out") }
        } else {
            OutlinedButton(onClick = onSignInGoogle) { Text("Sign in with Google") }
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
private fun ProductionBackupSection(
    productions: List<ProductionEntity>,
    activeProductionId: Long,
    showImportBox: Boolean,
    importJsonText: String,
    onSelectProduction: (Long) -> Unit,
    onExportBackupJson: () -> Unit,
    onToggleImportBox: () -> Unit,
    onImportTextChange: (String) -> Unit,
    onCommitImport: () -> Unit,
) {
    Text("Productions & Local Backups", style = MaterialTheme.typography.titleMedium)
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
        OutlinedButton(onClick = onExportBackupJson) { Text("Export JSON Backup") }
        OutlinedButton(onClick = onToggleImportBox) { Text("Import JSON") }
    }
    if (showImportBox) {
        OutlinedTextField(
            value = importJsonText,
            onValueChange = onImportTextChange,
            label = { Text("Paste Shoot Backup JSON") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onCommitImport) {
            Text("Restore Shoot")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HardwarePrefsSection(
    userPrefs: UserPrefsSnapshot,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticClapChange: (Boolean) -> Unit,
    onTorchToggle: (Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Text("Monitor & Set Hardware", style = MaterialTheme.typography.titleMedium)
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
        label = "Material You Dynamic Color",
        checked = userPrefs.useDynamicColor,
        onCheckedChange = onDynamicColorChange,
    )
    SettingSwitchRow(
        label = "Haptic Clapper Snap",
        checked = userPrefs.hapticClapEnabled,
        onCheckedChange = onHapticClapChange,
    )
    SettingSwitchRow(
        label = "Camera LED Torch Sync Pulse",
        checked = userPrefs.torchSyncEnabled,
        onCheckedChange = onTorchToggle,
    )
    TextButton(onClick = onOpenPrivacy) {
        Text("Privacy Policy & Offline Guarantee")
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
