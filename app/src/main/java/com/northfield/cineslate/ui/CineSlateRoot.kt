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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    CineSlateEffects(
        statusBanner = statusBanner,
        pendingShare = pendingShare,
        snackbarHostState = snackbarHostState,
        context = context,
        viewModel = viewModel,
    )

    val (activeSensor, fovCalc, dofCalc) = remember(opticsState, allSensors) {
        viewModel.computeCurrentOptics()
    }

    CineSlateTheme(
        themePreference = userPrefs.themePreference,
        useDynamicColor = userPrefs.useDynamicColor,
    ) {
        CineSlateRootSurface(
            activity = activity,
            viewModel = viewModel,
            snackbarHostState = snackbarHostState,
            userPrefs = userPrefs,
            entitlement = entitlement,
            productions = productions,
            activeProduction = activeProduction,
            shots = shots,
            takes = takes,
            activeScript = activeScript,
            allSensors = allSensors,
            scheduleSummary = scheduleSummary,
            activeTab = activeTab,
            slateState = slateState,
            opticsState = opticsState,
            fovCalc = fovCalc,
            dofCalc = dofCalc,
            breakdownState = breakdownState,
            cloudAuthState = cloudAuthState,
            showStudioSheet = showStudioSheet,
            showNewProdDialog = showNewProdDialog,
            showAddShotDialog = showAddShotDialog,
            isPipActive = isPipActive,
            onEnterPipRequested = onEnterPipRequested,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CineSlateRootSurface(
    activity: Activity?,
    viewModel: CineSlateViewModel,
    snackbarHostState: SnackbarHostState,
    userPrefs: com.northfield.cineslate.data.preferences.UserPrefsSnapshot,
    entitlement: com.northfield.cineslate.data.billing.EntitlementState,
    productions: List<com.northfield.cineslate.data.local.ProductionEntity>,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    shots: List<com.northfield.cineslate.data.local.ShotEntity>,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    scheduleSummary: com.northfield.cineslate.domain.ScheduleVarianceSummary,
    activeTab: FieldClipboardTab,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    breakdownState: com.northfield.cineslate.ui.state.BreakdownSheetState,
    cloudAuthState: com.northfield.cineslate.data.cloud.CloudAuthState,
    showStudioSheet: Boolean,
    showNewProdDialog: Boolean,
    showAddShotDialog: Boolean,
    isPipActive: Boolean,
    onEnterPipRequested: () -> Unit,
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
            CineSlateScaffoldShell(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                activeTab = activeTab,
                activeProduction = activeProduction,
                shots = shots,
                takes = takes,
                activeScript = activeScript,
                allSensors = allSensors,
                scheduleSummary = scheduleSummary,
                slateState = slateState,
                opticsState = opticsState,
                fovCalc = fovCalc,
                dofCalc = dofCalc,
                isPro = entitlement.isPro,
                hapticClapEnabled = userPrefs.hapticClapEnabled,
                onEnterPipRequested = onEnterPipRequested,
            )
        }

        CineSlateOverlays(
            activity = activity,
            viewModel = viewModel,
            entitlement = entitlement,
            userPrefs = userPrefs,
            cloudAuthState = cloudAuthState,
            productions = productions,
            activeProduction = activeProduction,
            slateState = slateState,
            opticsState = opticsState,
            breakdownState = breakdownState,
            showAddShotDialog = showAddShotDialog,
            showNewProdDialog = showNewProdDialog,
            showStudioSheet = showStudioSheet,
        )
    }
}

@Composable
private fun CineSlateEffects(
    statusBanner: String?,
    pendingShare: com.northfield.cineslate.ui.state.ExportSharePayload?,
    snackbarHostState: SnackbarHostState,
    context: android.content.Context,
    viewModel: CineSlateViewModel,
) {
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
}

@Composable
private fun CineSlateScaffoldShell(
    viewModel: CineSlateViewModel,
    snackbarHostState: SnackbarHostState,
    activeTab: FieldClipboardTab,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    shots: List<com.northfield.cineslate.data.local.ShotEntity>,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    scheduleSummary: com.northfield.cineslate.domain.ScheduleVarianceSummary,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    isPro: Boolean,
    hapticClapEnabled: Boolean,
    onEnterPipRequested: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isSplitPane = maxWidth >= 600.dp
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                FieldClipboardTopStrip(
                    productionTitle = activeProduction?.title ?: "CineSlate",
                    rollSceneTake = "${slateState.roll}/${slateState.scene}/T${slateState.takeNumber}",
                    isPro = isPro,
                    onOpenStudio = { viewModel.setShowStudioSheet(true) },
                )
            },
            bottomBar = {
                AnimatedVisibility(visible = !isSplitPane) {
                    CineSlateBottomBar(
                        activeTab = activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            CineSlateWorkspaceBody(
                isSplitPane = isSplitPane,
                activeTab = activeTab,
                viewModel = viewModel,
                activeProduction = activeProduction,
                shots = shots,
                takes = takes,
                activeScript = activeScript,
                allSensors = allSensors,
                scheduleSummary = scheduleSummary,
                slateState = slateState,
                opticsState = opticsState,
                fovCalc = fovCalc,
                dofCalc = dofCalc,
                isPro = isPro,
                hapticClapEnabled = hapticClapEnabled,
                onEnterPipRequested = onEnterPipRequested,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun CineSlateBottomBar(
    activeTab: FieldClipboardTab,
    onSelectTab: (FieldClipboardTab) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeTab == FieldClipboardTab.SHOTS,
            onClick = { onSelectTab(FieldClipboardTab.SHOTS) },
            icon = { Icon(Icons.Outlined.FormatListBulleted, contentDescription = null) },
            label = { Text("Shots") },
            modifier = Modifier.testTag("nav_shots"),
        )
        NavigationBarItem(
            selected = activeTab == FieldClipboardTab.SLATE,
            onClick = { onSelectTab(FieldClipboardTab.SLATE) },
            icon = { Icon(Icons.Outlined.MovieCreation, contentDescription = null) },
            label = { Text("Slate") },
            modifier = Modifier.testTag("nav_slate"),
        )
        NavigationBarItem(
            selected = activeTab == FieldClipboardTab.OPTICS,
            onClick = { onSelectTab(FieldClipboardTab.OPTICS) },
            icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = null) },
            label = { Text("Optics") },
            modifier = Modifier.testTag("nav_optics"),
        )
        NavigationBarItem(
            selected = activeTab == FieldClipboardTab.PROMPTER,
            onClick = { onSelectTab(FieldClipboardTab.PROMPTER) },
            icon = { Icon(Icons.Outlined.Subtitles, contentDescription = null) },
            label = { Text("Prompter") },
            modifier = Modifier.testTag("nav_prompter"),
        )
    }
}

@Composable
private fun CineSlateWorkspaceBody(
    isSplitPane: Boolean,
    activeTab: FieldClipboardTab,
    viewModel: CineSlateViewModel,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    shots: List<com.northfield.cineslate.data.local.ShotEntity>,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    scheduleSummary: com.northfield.cineslate.domain.ScheduleVarianceSummary,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    isPro: Boolean,
    hapticClapEnabled: Boolean,
    onEnterPipRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isSplitPane) {
        Row(modifier = modifier.fillMaxSize()) {
            ShotsClipboardPane(
                production = activeProduction,
                shots = shots,
                scheduleSummary = scheduleSummary,
                isPro = isPro,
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
            CineSlateRightSplitColumn(
                activeTab = activeTab,
                viewModel = viewModel,
                activeProduction = activeProduction,
                takes = takes,
                activeScript = activeScript,
                allSensors = allSensors,
                slateState = slateState,
                opticsState = opticsState,
                fovCalc = fovCalc,
                dofCalc = dofCalc,
                isPro = isPro,
                hapticClapEnabled = hapticClapEnabled,
                onEnterPipRequested = onEnterPipRequested,
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight(),
            )
        }
    } else {
        CineSlateCompactTabContent(
            activeTab = activeTab,
            viewModel = viewModel,
            activeProduction = activeProduction,
            shots = shots,
            takes = takes,
            activeScript = activeScript,
            allSensors = allSensors,
            scheduleSummary = scheduleSummary,
            slateState = slateState,
            opticsState = opticsState,
            fovCalc = fovCalc,
            dofCalc = dofCalc,
            isPro = isPro,
            hapticClapEnabled = hapticClapEnabled,
            onEnterPipRequested = onEnterPipRequested,
            modifier = modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun CineSlateRightSplitColumn(
    activeTab: FieldClipboardTab,
    viewModel: CineSlateViewModel,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    isPro: Boolean,
    hapticClapEnabled: Boolean,
    onEnterPipRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rightTabs = listOf(
        FieldClipboardTab.SLATE,
        FieldClipboardTab.OPTICS,
        FieldClipboardTab.PROMPTER,
    )
    val selectedRight = if (activeTab == FieldClipboardTab.SHOTS) FieldClipboardTab.SLATE else activeTab
    Column(modifier = modifier) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            rightTabs.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = selectedRight == tab,
                    onClick = { viewModel.selectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = rightTabs.size),
                ) {
                    Text(tab.label)
                }
            }
        }
        CineSlateToolTab(
            tab = selectedRight,
            viewModel = viewModel,
            activeProduction = activeProduction,
            takes = takes,
            activeScript = activeScript,
            allSensors = allSensors,
            slateState = slateState,
            opticsState = opticsState,
            fovCalc = fovCalc,
            dofCalc = dofCalc,
            isPro = isPro,
            hapticClapEnabled = hapticClapEnabled,
            onEnterPipRequested = onEnterPipRequested,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CineSlateCompactTabContent(
    activeTab: FieldClipboardTab,
    viewModel: CineSlateViewModel,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    shots: List<com.northfield.cineslate.data.local.ShotEntity>,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    scheduleSummary: com.northfield.cineslate.domain.ScheduleVarianceSummary,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    isPro: Boolean,
    hapticClapEnabled: Boolean,
    onEnterPipRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        if (activeTab == FieldClipboardTab.SHOTS) {
            ShotsClipboardPane(
                production = activeProduction,
                shots = shots,
                scheduleSummary = scheduleSummary,
                isPro = isPro,
                onAddShotClick = { viewModel.setShowAddShotDialog(true) },
                onNewProductionClick = { viewModel.setShowNewProductionDialog(true) },
                onOpenBreakdownClick = { viewModel.openBreakdownSheet(true) },
                onExportCsvClick = viewModel::exportShotListCsv,
                onExportPdfClick = viewModel::exportCallSheetPdf,
                onToggleShotCompleted = viewModel::toggleShotCompleted,
                onMoveShot = viewModel::moveShot,
                onDeleteShot = viewModel::deleteShot,
            )
        } else {
            CineSlateToolTab(
                tab = activeTab,
                viewModel = viewModel,
                activeProduction = activeProduction,
                takes = takes,
                activeScript = activeScript,
                allSensors = allSensors,
                slateState = slateState,
                opticsState = opticsState,
                fovCalc = fovCalc,
                dofCalc = dofCalc,
                isPro = isPro,
                hapticClapEnabled = hapticClapEnabled,
                onEnterPipRequested = onEnterPipRequested,
            )
        }
    }
}

@Composable
private fun CineSlateToolTab(
    tab: FieldClipboardTab,
    viewModel: CineSlateViewModel,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    takes: List<com.northfield.cineslate.data.local.SlateTakeEntity>,
    activeScript: com.northfield.cineslate.data.local.ScriptDocumentEntity?,
    allSensors: List<com.northfield.cineslate.domain.CameraSensorPreset>,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    fovCalc: com.northfield.cineslate.domain.FovCalculation,
    dofCalc: com.northfield.cineslate.domain.DofCalculation,
    isPro: Boolean,
    hapticClapEnabled: Boolean,
    onEnterPipRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (tab) {
        FieldClipboardTab.OPTICS -> OpticsHudPane(
            opticsState = opticsState,
            sensors = allSensors,
            activeSensor = allSensors.firstOrNull { it.id == opticsState.selectedSensorId } ?: allSensors.first(),
            fov = fovCalc,
            dof = dofCalc,
            isPro = isPro,
            onUpdateOptics = viewModel::updateOptics,
            onAddCustomSensor = viewModel::addCustomSensor,
            modifier = modifier,
        )
        FieldClipboardTab.PROMPTER -> TeleprompterPane(
            scriptDoc = activeScript,
            isPipActive = false,
            onEnterPipClick = onEnterPipRequested,
            onSaveScript = viewModel::saveScriptDocument,
            modifier = modifier,
        )
        else -> DigitalSlatePane(
            production = activeProduction,
            slateState = slateState,
            takes = takes,
            hapticClapEnabled = hapticClapEnabled,
            isPro = isPro,
            onClapClick = viewModel::clapSlate,
            onUpdateMeta = viewModel::updateSlateMeta,
            onToggleTakeCircled = viewModel::toggleTakeCircled,
            onDeleteTake = viewModel::deleteTake,
            onExportAleClick = viewModel::exportTakesAle,
            modifier = modifier,
        )
    }
}

@Composable
private fun CineSlateOverlays(
    activity: Activity?,
    viewModel: CineSlateViewModel,
    entitlement: com.northfield.cineslate.data.billing.EntitlementState,
    userPrefs: com.northfield.cineslate.data.preferences.UserPrefsSnapshot,
    cloudAuthState: com.northfield.cineslate.data.cloud.CloudAuthState,
    productions: List<com.northfield.cineslate.data.local.ProductionEntity>,
    activeProduction: com.northfield.cineslate.data.local.ProductionEntity?,
    slateState: com.northfield.cineslate.ui.state.SlateUiState,
    opticsState: com.northfield.cineslate.ui.state.OpticsUiState,
    breakdownState: com.northfield.cineslate.ui.state.BreakdownSheetState,
    showAddShotDialog: Boolean,
    showNewProdDialog: Boolean,
    showStudioSheet: Boolean,
) {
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
            onLaunchPurchase = { sku -> if (activity != null) viewModel.launchPurchase(activity, sku) },
            onRestorePurchases = viewModel::restorePurchases,
            onToggleProPreview = viewModel::setProPreviewEnabled,
            onSignInGoogle = { if (activity != null) viewModel.signInWithGoogle(activity) },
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
                    text = "CINESLATE",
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
                    text = if (isPro) "PRO" else "FREE",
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
                    contentDescription = "Open Studio Pro and Sync Settings",
                )
            }
        }
    }
}
