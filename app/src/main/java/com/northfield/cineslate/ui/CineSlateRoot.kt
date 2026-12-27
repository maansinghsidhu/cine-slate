package com.northfield.cineslate.ui

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cineslate.R
import com.northfield.cineslate.ui.screens.AddShotDialog
import com.northfield.cineslate.ui.screens.DigitalSlatePane
import com.northfield.cineslate.ui.screens.NewProductionDialog
import com.northfield.cineslate.ui.screens.OpticsHudPane
import com.northfield.cineslate.ui.screens.ScriptBreakdownModalSheet
import com.northfield.cineslate.ui.screens.ShotsClipboardPane
import com.northfield.cineslate.ui.screens.StudioProSyncSheet
import com.northfield.cineslate.ui.screens.TeleprompterPane
import com.northfield.cineslate.ui.state.CineSlateViewModel
import com.northfield.cineslate.ui.state.FieldClipboardTab
import com.northfield.cineslate.ui.theme.CineSlateTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CineSlateRoot(
    viewModel: CineSlateViewModel,
    onEnterPipRequested: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val entitlement by viewModel.entitlement.collectAsStateWithLifecycle()
    val productions by viewModel.productions.collectAsStateWithLifecycle()
    val activeProduction by viewModel.activeProduction.collectAsStateWithLifecycle()
    val shots by viewModel.shots.collectAsStateWithLifecycle()
    val takes by viewModel.takes.collectAsStateWithLifecycle()
    val activeScript by viewModel.activeScript.collectAsStateWithLifecycle()
    val allSensors by viewModel.allSensorPresets.collectAsStateWithLifecycle()
    val scheduleSummary by viewModel.scheduleSummary.collectAsStateWithLifecycle()

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val slateState by viewModel.slateState.collectAsStateWithLifecycle()
    val opticsState by viewModel.opticsState.collectAsStateWithLifecycle()
    val breakdownState by viewModel.breakdownState.collectAsStateWithLifecycle()
    val cloudAuthState by viewModel.cloudAuthState.collectAsStateWithLifecycle()
    val showStudioSheet by viewModel.showStudioSheet.collectAsStateWithLifecycle()
    val showNewProdDialog by viewModel.showNewProductionDialog.collectAsStateWithLifecycle()
    val showAddShotDialog by viewModel.showAddShotDialog.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val pendingShare by viewModel.pendingShare.collectAsStateWithLifecycle()
    val isPipActive by viewModel.isPipActive.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    LaunchedEffect(pendingShare) {
        val payload = pendingShare ?: return@LaunchedEffect
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = payload.mimeType
            putExtra(Intent.EXTRA_STREAM, payload.uri)
            putExtra(Intent.EXTRA_SUBJECT, payload.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, payload.title))
        }
        viewModel.clearPendingShare()
    }

    val (activeSensor, fovCalc, dofCalc) = remember(opticsState, allSensors) {
        viewModel.computeCurrentOptics()
    }

    CineSlateTheme(
        themePreference = userPrefs.themePreference,
        useDynamicColor = userPrefs.useDynamicColor,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            if (isPipActive) {
                TeleprompterPane(
                    scriptDoc = activeScript,
                    isPipActive = true,
                    onEnterPipClick = onEnterPipRequested,
                    onSaveScript = viewModel::saveScriptDocument,
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isSplitPane = maxWidth >= 600.dp

                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            FieldClipboardTopStrip(
                                productionTitle = activeProduction?.title ?: stringResource(R.string.app_name),
                                rollSceneTake = "${slateState.roll}/${slateState.scene}/T${slateState.takeNumber}",
                                isPro = entitlement.isPro,
                                onOpenStudio = { viewModel.setShowStudioSheet(true) },
                            )
                        },
                        bottomBar = {
                            AnimatedVisibility(visible = !isSplitPane) {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = activeTab == FieldClipboardTab.SHOTS,
                                        onClick = { viewModel.selectTab(FieldClipboardTab.SHOTS) },
                                        icon = { Icon(Icons.Outlined.FormatListBulleted, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_shots)) },
                                        modifier = Modifier.testTag("nav_shots"),
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == FieldClipboardTab.SLATE,
                                        onClick = { viewModel.selectTab(FieldClipboardTab.SLATE) },
                                        icon = { Icon(Icons.Outlined.MovieCreation, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_slate)) },
                                        modifier = Modifier.testTag("nav_slate"),
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == FieldClipboardTab.OPTICS,
                                        onClick = { viewModel.selectTab(FieldClipboardTab.OPTICS) },
                                        icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_optics)) },
                                        modifier = Modifier.testTag("nav_optics"),
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == FieldClipboardTab.PROMPTER,
                                        onClick = { viewModel.selectTab(FieldClipboardTab.PROMPTER) },
                                        icon = { Icon(Icons.Outlined.Subtitles, contentDescription = null) },
                                        label = { Text(stringResource(R.string.nav_prompter)) },
                                        modifier = Modifier.testTag("nav_prompter"),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        if (isSplitPane) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                ShotsClipboardPane(
                                    production = activeProduction,
                                    shots = shots,
                                    scheduleSummary = scheduleSummary,
                                    isPro = entitlement.isPro,
                                    onAddShotClick = { viewModel.setShowAddShotDialog(true) },
                                    onNewProductionClick = { viewModel.setShowNewProductionDialog(true) },
                                    onOpenBreakdownClick = { viewModel.openBreakdownSheet(true) },
                                    onExportCsvClick = viewModel::exportShotListCsv,
                                    onExportPdfClick = viewModel::exportCallSheetPdf,
                                    onToggleShotCompleted = viewModel::toggleShotCompleted,
                                    onMoveShot = viewModel::moveShot,
                                    onDeleteShot = viewModel::deleteShot,
                                    modifier = Modifier
                                        .weight(0.46f)
                                        .fillMaxHeight(),
                                )
                                VerticalDivider()
                                Column(
                                    modifier = Modifier
                                        .weight(0.54f)
                                        .fillMaxHeight(),
                                ) {
                                    val rightTabs = listOf(
                                        FieldClipboardTab.SLATE,
                                        FieldClipboardTab.OPTICS,
                                        FieldClipboardTab.PROMPTER,
                                    )
                                    val selectedRight = if (activeTab == FieldClipboardTab.SHOTS) {
                                        FieldClipboardTab.SLATE
                                    } else {
                                        activeTab
                                    }
                                    SingleChoiceSegmentedButtonRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                    ) {
                                        rightTabs.forEachIndexed { idx, tab ->
                                            val labelRes = when (tab) {
                                                FieldClipboardTab.SLATE -> R.string.nav_slate
                                                FieldClipboardTab.OPTICS -> R.string.nav_optics
                                                FieldClipboardTab.PROMPTER -> R.string.nav_prompter
                                                FieldClipboardTab.SHOTS -> R.string.nav_shots
                                            }
                                            SegmentedButton(
                                                selected = selectedRight == tab,
                                                onClick = { viewModel.selectTab(tab) },
                                                shape = SegmentedButtonDefaults.itemShape(
                                                    index = idx,
                                                    count = rightTabs.size,
                                                ),
                                            ) {
                                                Text(stringResource(labelRes))
                                            }
                                        }
                                    }
                                    when (selectedRight) {
                                        FieldClipboardTab.OPTICS -> OpticsHudPane(
                                            opticsState = opticsState,
                                            sensors = allSensors,
                                            activeSensor = activeSensor,
                                            fov = fovCalc,
                                            dof = dofCalc,
                                            isPro = entitlement.isPro,
                                            onUpdateOptics = viewModel::updateOptics,
                                            onAddCustomSensor = viewModel::addCustomSensor,
                                            modifier = Modifier.weight(1f),
                                        )
                                        FieldClipboardTab.PROMPTER -> TeleprompterPane(
                                            scriptDoc = activeScript,
                                            isPipActive = false,
                                            onEnterPipClick = onEnterPipRequested,
                                            onSaveScript = viewModel::saveScriptDocument,
                                            modifier = Modifier.weight(1f),
                                        )
                                        else -> DigitalSlatePane(
                                            production = activeProduction,
                                            slateState = slateState,
                                            takes = takes,
                                            hapticClapEnabled = userPrefs.hapticClapEnabled,
                                            isPro = entitlement.isPro,
                                            onClapClick = viewModel::clapSlate,
                                            onUpdateMeta = viewModel::updateSlateMeta,
                                            onToggleTakeCircled = viewModel::toggleTakeCircled,
                                            onDeleteTake = viewModel::deleteTake,
                                            onExportAleClick = viewModel::exportTakesAle,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                when (activeTab) {
                                    FieldClipboardTab.SHOTS -> ShotsClipboardPane(
                                        production = activeProduction,
                                        shots = shots,
                                        scheduleSummary = scheduleSummary,
                                        isPro = entitlement.isPro,
                                        onAddShotClick = { viewModel.setShowAddShotDialog(true) },
                                        onNewProductionClick = { viewModel.setShowNewProductionDialog(true) },
                                        onOpenBreakdownClick = { viewModel.openBreakdownSheet(true) },
                                        onExportCsvClick = viewModel::exportShotListCsv,
                                        onExportPdfClick = viewModel::exportCallSheetPdf,
                                        onToggleShotCompleted = viewModel::toggleShotCompleted,
                                        onMoveShot = viewModel::moveShot,
                                        onDeleteShot = viewModel::deleteShot,
                                    )
                                    FieldClipboardTab.SLATE -> DigitalSlatePane(
                                        production = activeProduction,
                                        slateState = slateState,
                                        takes = takes,
                                        hapticClapEnabled = userPrefs.hapticClapEnabled,
                                        isPro = entitlement.isPro,
                                        onClapClick = viewModel::clapSlate,
                                        onUpdateMeta = viewModel::updateSlateMeta,
                                        onToggleTakeCircled = viewModel::toggleTakeCircled,
                                        onDeleteTake = viewModel::deleteTake,
                                        onExportAleClick = viewModel::exportTakesAle,
                                    )
                                    FieldClipboardTab.OPTICS -> OpticsHudPane(
                                        opticsState = opticsState,
                                        sensors = allSensors,
                                        activeSensor = activeSensor,
                                        fov = fovCalc,
                                        dof = dofCalc,
                                        isPro = entitlement.isPro,
                                        onUpdateOptics = viewModel::updateOptics,
                                        onAddCustomSensor = viewModel::addCustomSensor,
                                    )
                                    FieldClipboardTab.PROMPTER -> TeleprompterPane(
                                        scriptDoc = activeScript,
                                        isPipActive = false,
                                        onEnterPipClick = onEnterPipRequested,
                                        onSaveScript = viewModel::saveScriptDocument,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showAddShotDialog) {
                AddShotDialog(
                    onDismiss = { viewModel.setShowAddShotDialog(false) },
                    onConfirm = viewModel::addShot,
                )
            }

            if (showNewProdDialog) {
                NewProductionDialog(
                    onDismiss = { viewModel.setShowNewProductionDialog(false) },
                    onCreate = { title, dir, dp, cam ->
                        viewModel.createProduction(
                            title = title,
                            director = dir,
                            dp = dp,
                            cameraBody = cam,
                            defaultFps = slateState.fps,
                            defaultSensorId = opticsState.selectedSensorId,
                        )
                    },
                )
            }

            if (breakdownState.isVisible) {
                ScriptBreakdownModalSheet(
                    state = breakdownState,
                    isPro = entitlement.isPro,
                    onDismiss = viewModel::closeBreakdownSheet,
                    onScriptChange = viewModel::updateBreakdownInput,
                    onAnalyzeClick = viewModel::runScriptBreakdown,
                    onCommitClick = viewModel::commitBreakdownShots,
                )
            }

            if (showStudioSheet) {
                StudioProSyncSheet(
                    entitlement = entitlement,
                    userPrefs = userPrefs,
                    cloudAuthState = cloudAuthState,
                    productions = productions,
                    activeProductionId = activeProduction?.id ?: 0L,
                    onDismiss = { viewModel.setShowStudioSheet(false) },
                    onSelectProduction = viewModel::selectProduction,
                    onLaunchPurchase = { sku ->
                        if (activity != null) viewModel.launchPurchase(activity, sku)
                    },
                    onRestorePurchases = viewModel::restorePurchases,
                    onToggleProPreview = viewModel::setProPreviewEnabled,
                    onSignInGoogle = {
                        if (activity != null) viewModel.signInWithGoogle(activity)
                    },
                    onSignOutCloud = viewModel::signOutCloud,
                    onSyncNow = viewModel::syncNow,
                    onThemeChange = viewModel::setThemePreference,
                    onDynamicColorChange = viewModel::setDynamicColor,
                    onHapticClapChange = viewModel::setHapticClap,
                    onTorchSyncChange = viewModel::setTorchSync,
                    onExportBackupJson = viewModel::exportProductionJson,
                    onImportBackupJson = viewModel::importProductionJson,
                )
            }
        }
    }
}

@Composable
private fun FieldClipboardTopStrip(
    productionTitle: String,
    rollSceneTake: String,
    isPro: Boolean,
    onOpenStudio: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.brand_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = productionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = rollSceneTake,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            Surface(
                color = if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(if (isPro) R.string.badge_pro else R.string.badge_free),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPro) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("tier_badge"),
                )
            }

            Spacer(Modifier.width(2.dp))

            IconButton(
                onClick = onOpenStudio,
                modifier = Modifier.testTag("studio_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_open_studio),
                )
            }
        }
    }
}
