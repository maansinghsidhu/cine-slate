package com.northfield.cineslate.ui.state

import android.app.Activity
import android.app.Application
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.cineslate.data.billing.EntitlementRepository
import com.northfield.cineslate.data.billing.EntitlementState
import com.northfield.cineslate.data.billing.PlayBillingEntitlementManager
import com.northfield.cineslate.data.cloud.CloudAuthState
import com.northfield.cineslate.data.cloud.FirebaseServiceBridge
import com.northfield.cineslate.data.export.PdfCallSheetExporter
import com.northfield.cineslate.data.local.CineSlateDatabase
import com.northfield.cineslate.data.local.CustomSensorEntity
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.ScriptDocumentEntity
import com.northfield.cineslate.data.local.ShotEntity
import com.northfield.cineslate.data.local.SlateTakeEntity
import com.northfield.cineslate.data.preferences.CineSlatePreferences
import com.northfield.cineslate.data.preferences.ThemePreference
import com.northfield.cineslate.data.preferences.UserPrefsSnapshot
import com.northfield.cineslate.data.repository.CineSlateRepository
import com.northfield.cineslate.domain.AnamorphicSqueeze
import com.northfield.cineslate.domain.AspectFrameGuide
import com.northfield.cineslate.domain.BreakdownShotSuggestion
import com.northfield.cineslate.domain.CameraSensorPreset
import com.northfield.cineslate.domain.CsvExportCodec
import com.northfield.cineslate.domain.DofCalculation
import com.northfield.cineslate.domain.FovCalculation
import com.northfield.cineslate.domain.OpticsEngine
import com.northfield.cineslate.domain.ProductionAnalytics
import com.northfield.cineslate.domain.ScheduleVarianceSummary
import com.northfield.cineslate.domain.ShotExportItem
import com.northfield.cineslate.domain.ShotScheduleInput
import com.northfield.cineslate.domain.SmpteFrameRate
import com.northfield.cineslate.domain.TakeExportItem
import com.northfield.cineslate.domain.TakeScheduleInput
import com.northfield.cineslate.domain.TimecodeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class FieldClipboardTab(val label: String) {
    SHOTS("Shots"),
    SLATE("Slate"),
    OPTICS("Optics"),
    PROMPTER("Prompter"),
}

data class SlateUiState(
    val roll: String = "A001",
    val scene: String = "1B",
    val takeNumber: Int = 1,
    val cameraTag: String = "A CAM",
    val isMos: Boolean = false,
    val isCircledNext: Boolean = true,
    val takeNotes: String = "",
    val fps: SmpteFrameRate = SmpteFrameRate.FPS_23_976,
    val isRolling: Boolean = false,
    val elapsedMs: Long = 0L,
    val sticksClosed: Boolean = false,
    val isFlashing: Boolean = false,
) {
    val formattedTimecode: String
        get() = TimecodeEngine.formatElapsedMs(elapsedMs, fps, baseOffsetMs = 3_600_000L)
}

data class OpticsUiState(
    val selectedSensorId: String = "arri_alexa_35",
    val focalLengthMm: Double = 35.0,
    val comparisonFocalMm: Double = 50.0,
    val apertureTStop: Double = 2.8,
    val subjectDistanceMeters: Double = 3.0,
    val aspectGuide: AspectFrameGuide = AspectFrameGuide.SCOPE_239,
    val squeeze: AnamorphicSqueeze = AnamorphicSqueeze.SPHERICAL_1X,
)

data class BreakdownSheetState(
    val isVisible: Boolean = false,
    val scriptInput: String = "",
    val isRunning: Boolean = false,
    val statusNote: String = "",
    val suggestions: List<BreakdownShotSuggestion> = emptyList(),
)

data class ExportSharePayload(
    val uri: Uri,
    val mimeType: String,
    val title: String,
)

// Unified ViewModel coordinating shots, digital slate, optics HUD, teleprompter, billing, and sync.
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class CineSlateViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CineSlateDatabase.getInstance(application)
    private val prefs = CineSlatePreferences(application)
    private val repository = CineSlateRepository(db.dao(), prefs)
    private val billingManager: EntitlementRepository = PlayBillingEntitlementManager(application)
    private val firebaseBridge = FirebaseServiceBridge(application)

    private val _activeTab = MutableStateFlow(FieldClipboardTab.SHOTS)
    val activeTab: StateFlow<FieldClipboardTab> = _activeTab.asStateFlow()

    private val _showStudioSheet = MutableStateFlow(false)
    val showStudioSheet: StateFlow<Boolean> = _showStudioSheet.asStateFlow()

    private val _showNewProductionDialog = MutableStateFlow(false)
    val showNewProductionDialog: StateFlow<Boolean> = _showNewProductionDialog.asStateFlow()

    private val _showAddShotDialog = MutableStateFlow(false)
    val showAddShotDialog: StateFlow<Boolean> = _showAddShotDialog.asStateFlow()

    private val _slateState = MutableStateFlow(SlateUiState())
    val slateState: StateFlow<SlateUiState> = _slateState.asStateFlow()

    private val _opticsState = MutableStateFlow(OpticsUiState())
    val opticsState: StateFlow<OpticsUiState> = _opticsState.asStateFlow()

    private val _breakdownState = MutableStateFlow(BreakdownSheetState())
    val breakdownState: StateFlow<BreakdownSheetState> = _breakdownState.asStateFlow()

    private val _cloudAuthState = MutableStateFlow(firebaseBridge.currentAuthState())
    val cloudAuthState: StateFlow<CloudAuthState> = _cloudAuthState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _pendingShare = MutableStateFlow<ExportSharePayload?>(null)
    val pendingShare: StateFlow<ExportSharePayload?> = _pendingShare.asStateFlow()

    private val _isPipActive = MutableStateFlow(false)
    val isPipActive: StateFlow<Boolean> = _isPipActive.asStateFlow()

    val userPrefs: StateFlow<UserPrefsSnapshot> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPrefsSnapshot())

    val entitlement: StateFlow<EntitlementState> = billingManager.state

    val productions: StateFlow<List<ProductionEntity>> = repository.observeProductions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeProduction: StateFlow<ProductionEntity?> = combine(
        productions,
        userPrefs,
    ) { list, prefSnap ->
        list.firstOrNull { it.id == prefSnap.activeProductionId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val shots: StateFlow<List<ShotEntity>> = activeProduction
        .flatMapLatest { prod ->
            if (prod == null) flowOf(emptyList()) else repository.observeShots(prod.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val takes: StateFlow<List<SlateTakeEntity>> = activeProduction
        .flatMapLatest { prod ->
            if (prod == null) flowOf(emptyList()) else repository.observeTakes(prod.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeScript: StateFlow<ScriptDocumentEntity?> = activeProduction
        .flatMapLatest { prod ->
            if (prod == null) flowOf(null) else repository.observeScript(prod.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val customSensors: StateFlow<List<CustomSensorEntity>> = repository.observeCustomSensors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allSensorPresets: StateFlow<List<CameraSensorPreset>> = combine(
        customSensors,
        entitlement,
    ) { custom, ent ->
        val customPresets = if (ent.isPro) {
            custom.map {
                CameraSensorPreset(
                    id = "custom_${it.id}",
                    name = it.name,
                    widthMm = it.widthMm,
                    heightMm = it.heightMm,
                    circleOfConfusionMm = it.cocMm,
                    isCustom = true,
                )
            }
        } else {
            emptyList()
        }
        OpticsEngine.builtInSensors + customPresets
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OpticsEngine.builtInSensors)

    val scheduleSummary: StateFlow<ScheduleVarianceSummary> = combine(shots, takes) { sList, tList ->
        ProductionAnalytics.computeScheduleVariance(
            shots = sList.map { ShotScheduleInput(it.estMinutes, it.isCompleted) },
            takes = tList.map { TakeScheduleInput(it.timecodeDurationMs, it.isCircled) },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ProductionAnalytics.computeScheduleVariance(emptyList(), emptyList()),
    )

    private var timerJob: Job? = null

    init {
        billingManager.start()
        viewModelScope.launch {
            val snap = prefs.getSnapshot()
            billingManager.setProPreviewEnabled(snap.proPreviewEnabled)
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: FieldClipboardTab) {
        _activeTab.value = tab
    }

    fun setPipActive(active: Boolean) {
        _isPipActive.value = active
    }

    fun setShowStudioSheet(show: Boolean) {
        _showStudioSheet.value = show
    }

    fun setShowNewProductionDialog(show: Boolean) {
        _showNewProductionDialog.value = show
    }

    fun setShowAddShotDialog(show: Boolean) {
        _showAddShotDialog.value = show
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearPendingShare() {
        _pendingShare.value = null
    }

    fun onHostResumed() {
        billingManager.refreshPurchases()
        _cloudAuthState.value = firebaseBridge.currentAuthState()
    }

    fun selectProduction(id: Long) {
        viewModelScope.launch {
            prefs.setActiveProductionId(id)
        }
    }

    fun createProduction(
        title: String,
        director: String,
        dp: String,
        cameraBody: String,
        defaultFps: SmpteFrameRate,
        defaultSensorId: String,
    ) {
        val currentList = productions.value
        val isPro = entitlement.value.isPro
        if (!isPro && currentList.isNotEmpty()) {
            _statusBanner.value = "Free tier supports 1 active shoot. Enable CineSlate Pro for unlimited multi-shoot productions."
            _showStudioSheet.value = true
            return
        }
        viewModelScope.launch {
            repository.createProduction(
                title = title,
                director = director,
                dp = dp,
                cameraBody = cameraBody,
                defaultFps = defaultFps.name,
                defaultSensorId = defaultSensorId,
            )
            _showNewProductionDialog.value = false
            _statusBanner.value = "Created production '$title'."
        }
    }

    fun addShot(
        sceneCode: String,
        title: String,
        shotSize: String,
        lensMm: Int,
        movement: String,
        estMinutes: Int,
        framingNote: String,
    ) {
        val prodId = activeProduction.value?.id ?: return
        viewModelScope.launch {
            repository.addShot(
                productionId = prodId,
                sceneCode = sceneCode,
                title = title,
                shotSize = shotSize,
                lensMm = lensMm,
                movement = movement,
                estMinutes = estMinutes,
                framingNote = framingNote,
            )
            _showAddShotDialog.value = false
            _statusBanner.value = "Added $sceneCode ($shotSize ${lensMm}mm)."
        }
    }

    fun toggleShotCompleted(shot: ShotEntity) {
        viewModelScope.launch {
            repository.toggleShotCompleted(shot)
        }
    }

    fun moveShot(shotId: Long, delta: Int) {
        val prodId = activeProduction.value?.id ?: return
        viewModelScope.launch {
            repository.moveShot(prodId, shotId, delta)
        }
    }

    fun deleteShot(shotId: Long) {
        viewModelScope.launch {
            repository.deleteShot(shotId)
        }
    }

    // Slate actions
    fun updateSlateMeta(
        roll: String? = null,
        scene: String? = null,
        takeNumber: Int? = null,
        cameraTag: String? = null,
        isMos: Boolean? = null,
        isCircledNext: Boolean? = null,
        takeNotes: String? = null,
        fps: SmpteFrameRate? = null,
    ) {
        _slateState.update { curr ->
            curr.copy(
                roll = roll ?: curr.roll,
                scene = scene ?: curr.scene,
                takeNumber = (takeNumber ?: curr.takeNumber).coerceAtLeast(1),
                cameraTag = cameraTag ?: curr.cameraTag,
                isMos = isMos ?: curr.isMos,
                isCircledNext = isCircledNext ?: curr.isCircledNext,
                takeNotes = takeNotes ?: curr.takeNotes,
                fps = fps ?: curr.fps,
            )
        }
    }

    fun clapSlate() {
        val wasRolling = _slateState.value.isRolling
        if (!wasRolling) {
            startRollTimer()
        } else {
            stopAndLogCurrentTake()
        }

        viewModelScope.launch {
            _slateState.update { it.copy(sticksClosed = true, isFlashing = true) }
            triggerTorchPulseIfEnabled()
            delay(130L)
            _slateState.update { it.copy(isFlashing = false) }
            delay(320L)
            if (!_slateState.value.isRolling) {
                _slateState.update { it.copy(sticksClosed = false) }
            }
        }
    }

    private fun startRollTimer() {
        timerJob?.cancel()
        val startWall = System.currentTimeMillis()
        _slateState.update { it.copy(isRolling = true, elapsedMs = 0L) }
        timerJob = viewModelScope.launch {
            while (true) {
                delay(42L)
                _slateState.update { it.copy(elapsedMs = System.currentTimeMillis() - startWall) }
            }
        }
    }

    fun stopAndLogCurrentTake() {
        timerJob?.cancel()
        val snapshot = _slateState.value
        val prodId = activeProduction.value?.id ?: return
        val duration = snapshot.elapsedMs
        val tc = snapshot.formattedTimecode
        viewModelScope.launch {
            repository.logSlateTake(
                productionId = prodId,
                roll = snapshot.roll,
                scene = snapshot.scene,
                takeNumber = snapshot.takeNumber,
                timecodeStart = tc,
                durationMs = duration,
                fps = snapshot.fps.label,
                cameraTag = snapshot.cameraTag,
                isMos = snapshot.isMos,
                isCircled = snapshot.isCircledNext,
                notes = snapshot.takeNotes,
            )
            _slateState.update {
                it.copy(
                    isRolling = false,
                    sticksClosed = false,
                    takeNumber = it.takeNumber + 1,
                    takeNotes = "",
                )
            }
            _statusBanner.value = "Logged ${snapshot.scene} Take ${snapshot.takeNumber} ($tc)."
        }
    }

    fun toggleTakeCircled(take: SlateTakeEntity) {
        viewModelScope.launch { repository.toggleTakeCircled(take) }
    }

    fun deleteTake(takeId: Long) {
        viewModelScope.launch { repository.deleteTake(takeId) }
    }

    private suspend fun triggerTorchPulseIfEnabled() {
        val snap = prefs.getSnapshot()
        if (!snap.torchSyncEnabled) return
        val ctx = getApplication<Application>()
        val hasCameraPerm = ctx.checkSelfPermission(android.Manifest.permission.CAMERA) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!hasCameraPerm) return

        withContext(Dispatchers.IO) {
            runCatching {
                val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return@runCatching
                val backCam = cm.cameraIdList.firstOrNull { id ->
                    val chars = cm.getCameraCharacteristics(id)
                    chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                        chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                } ?: return@runCatching
                cm.setTorchMode(backCam, true)
                delay(90L)
                cm.setTorchMode(backCam, false)
            }
        }
    }

    // Optics actions
    fun updateOptics(
        sensorId: String? = null,
        focalLengthMm: Double? = null,
        comparisonFocalMm: Double? = null,
        apertureTStop: Double? = null,
        subjectDistanceMeters: Double? = null,
        aspectGuide: AspectFrameGuide? = null,
        squeeze: AnamorphicSqueeze? = null,
    ) {
        val isPro = entitlement.value.isPro
        if (squeeze != null && squeeze != AnamorphicSqueeze.SPHERICAL_1X && !isPro) {
            _statusBanner.value = "Anamorphic desqueeze guides are unlocked with CineSlate Pro."
            _showStudioSheet.value = true
            return
        }
        _opticsState.update { curr ->
            curr.copy(
                selectedSensorId = sensorId ?: curr.selectedSensorId,
                focalLengthMm = focalLengthMm ?: curr.focalLengthMm,
                comparisonFocalMm = comparisonFocalMm ?: curr.comparisonFocalMm,
                apertureTStop = apertureTStop ?: curr.apertureTStop,
                subjectDistanceMeters = subjectDistanceMeters ?: curr.subjectDistanceMeters,
                aspectGuide = aspectGuide ?: curr.aspectGuide,
                squeeze = squeeze ?: curr.squeeze,
            )
        }
    }

    fun addCustomSensor(name: String, widthMm: Double, heightMm: Double, cocMm: Double) {
        if (!entitlement.value.isPro) {
            _statusBanner.value = "Custom camera sensors require CineSlate Pro."
            _showStudioSheet.value = true
            return
        }
        viewModelScope.launch {
            repository.addCustomSensor(name, widthMm, heightMm, cocMm)
            _statusBanner.value = "Saved custom sensor '$name'."
        }
    }

    fun computeCurrentOptics(): Triple<CameraSensorPreset, FovCalculation, DofCalculation> {
        val state = _opticsState.value
        val sensor = OpticsEngine.findSensor(state.selectedSensorId, allSensorPresets.value)
        val fov = OpticsEngine.calculateFov(
            sensor = sensor,
            focalLengthMm = state.focalLengthMm,
            subjectDistanceMeters = state.subjectDistanceMeters,
            squeeze = state.squeeze,
        )
        val dof = OpticsEngine.calculateDof(
            sensor = sensor,
            focalLengthMm = state.focalLengthMm,
            apertureTStop = state.apertureTStop,
            subjectDistanceMeters = state.subjectDistanceMeters,
        )
        return Triple(sensor, fov, dof)
    }

    // Script / Teleprompter
    fun saveScriptDocument(
        title: String,
        bodyText: String,
        wpm: Int,
        fontSizeSp: Int,
        mirrorH: Boolean,
        mirrorV: Boolean,
    ) {
        val prodId = activeProduction.value?.id ?: return
        viewModelScope.launch {
            repository.saveScript(prodId, title, bodyText, wpm, fontSizeSp, mirrorH, mirrorV)
        }
    }

    // AI / Fountain Breakdown
    fun openBreakdownSheet(prefillFromActiveScript: Boolean) {
        val scriptText = if (prefillFromActiveScript) activeScript.value?.bodyText.orEmpty() else ""
        _breakdownState.update {
            it.copy(
                isVisible = true,
                scriptInput = it.scriptInput.ifBlank { scriptText },
            )
        }
    }

    fun closeBreakdownSheet() {
        _breakdownState.update { it.copy(isVisible = false) }
    }

    fun updateBreakdownInput(text: String) {
        _breakdownState.update { it.copy(scriptInput = text) }
    }

    fun runScriptBreakdown() {
        val input = _breakdownState.value.scriptInput
        val cam = activeProduction.value?.cameraBody ?: "Cinema Camera"
        val isPro = entitlement.value.isPro
        viewModelScope.launch {
            _breakdownState.update { it.copy(isRunning = true, statusNote = "Analyzing scenes...") }
            val result = firebaseBridge.generateScriptBreakdown(input, cam, isPro)
            _breakdownState.update {
                it.copy(
                    isRunning = false,
                    suggestions = result.shots,
                    statusNote = result.summaryNote,
                )
            }
        }
    }

    fun commitBreakdownShots() {
        val prodId = activeProduction.value?.id ?: return
        val items = _breakdownState.value.suggestions
        if (items.isEmpty()) return
        viewModelScope.launch {
            repository.appendBreakdownShots(prodId, items)
            _breakdownState.update { it.copy(isVisible = false, suggestions = emptyList()) }
            _statusBanner.value = "Appended ${items.size} shots to active shoot."
        }
    }

    // Exports (Free CSV & Pro PDF / ALE / JSON)
    fun exportShotListCsv() {
        val prod = activeProduction.value ?: return
        val shotList = shots.value
        viewModelScope.launch {
            val csv = CsvExportCodec.exportShotListCsv(
                productionTitle = prod.title,
                shots = shotList.map {
                    ShotExportItem(
                        sceneCode = it.sceneCode,
                        shotNumber = it.shotNumber,
                        title = it.title,
                        shotSize = it.shotSize,
                        lensMm = it.lensMm,
                        movement = it.movement,
                        estMinutes = it.estMinutes,
                        status = it.status,
                        framingNote = it.framingNote,
                    )
                },
            )
            val uri = PdfCallSheetExporter.writeTextExport(
                context = getApplication(),
                fileName = "cineslate_shots_${prod.id}.csv",
                content = csv,
            )
            _pendingShare.value = ExportSharePayload(uri, "text/csv", "${prod.title} Shot List CSV")
        }
    }

    fun exportCallSheetPdf() {
        if (!entitlement.value.isPro) {
            _statusBanner.value = "Client/DP PDF Call-Sheet export requires CineSlate Pro."
            _showStudioSheet.value = true
            return
        }
        val prod = activeProduction.value ?: return
        val shotList = shots.value
        val takeList = takes.value
        viewModelScope.launch {
            val uri = PdfCallSheetExporter.writeCallSheetPdf(getApplication(), prod, shotList, takeList)
            _pendingShare.value = ExportSharePayload(uri, "application/pdf", "${prod.title} Call Sheet")
        }
    }

    fun exportTakesAle() {
        if (!entitlement.value.isPro) {
            _statusBanner.value = "ALE Take-Log export requires CineSlate Pro."
            _showStudioSheet.value = true
            return
        }
        val prod = activeProduction.value ?: return
        val takeList = takes.value
        viewModelScope.launch {
            val ale = CsvExportCodec.exportTakesAle(
                productionTitle = prod.title,
                takes = takeList.map {
                    TakeExportItem(
                        roll = it.roll,
                        scene = it.scene,
                        takeNumber = it.takeNumber,
                        timecodeStart = it.timecodeStart,
                        durationMs = it.timecodeDurationMs,
                        fps = it.fps,
                        cameraTag = it.cameraTag,
                        isMos = it.isMos,
                        isCircled = it.isCircled,
                        notes = it.notes,
                    )
                },
            )
            val uri = PdfCallSheetExporter.writeTextExport(
                context = getApplication(),
                fileName = "cineslate_takes_${prod.id}.ale",
                content = ale,
            )
            _pendingShare.value = ExportSharePayload(uri, "text/plain", "${prod.title} ALE Log")
        }
    }

    fun exportProductionJson() {
        val prodId = activeProduction.value?.id ?: return
        viewModelScope.launch {
            val json = repository.buildProductionJsonBackup(prodId) ?: return@launch
            val uri = PdfCallSheetExporter.writeTextExport(
                context = getApplication(),
                fileName = "cineslate_backup_$prodId.json",
                content = json,
            )
            _pendingShare.value = ExportSharePayload(uri, "application/json", "CineSlate Shoot Backup")
        }
    }

    fun importProductionJson(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importProductionJsonBackup(rawJson)
            _statusBanner.value = res.fold(
                onSuccess = { "Imported shoot backup successfully." },
                onFailure = { err -> err.localizedMessage ?: "Import rejected." },
            )
        }
    }

    // Settings, Billing & Cloud Sync
    fun setThemePreference(pref: ThemePreference) {
        viewModelScope.launch { prefs.setThemePreference(pref) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.setUseDynamicColor(enabled) }
    }

    fun setHapticClap(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticClapEnabled(enabled) }
    }

    fun setTorchSync(enabled: Boolean) {
        viewModelScope.launch { prefs.setTorchSyncEnabled(enabled) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            billingManager.setProPreviewEnabled(enabled)
            runCatching { prefs.setProPreviewEnabled(enabled) }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = firebaseBridge.signInWithGoogle(activity)
            res.onSuccess { authState ->
                _cloudAuthState.value = authState
                _statusBanner.value = "Signed in as ${authState.email ?: authState.uid}."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Google Sign-In unavailable."
            }
        }
    }

    fun signOutCloud() {
        firebaseBridge.signOut()
        _cloudAuthState.value = firebaseBridge.currentAuthState()
        _statusBanner.value = "Signed out of Cloud Sync."
    }

    fun syncNow() {
        if (!entitlement.value.isPro) {
            _statusBanner.value = "Multi-device Cloud Sync requires CineSlate Pro."
            return
        }
        val prod = activeProduction.value ?: return
        viewModelScope.launch {
            val prodSnap = repository.getProductionSnapshot(prod.id) ?: return@launch
            val shotSnap = repository.getShotsSnapshot(prod.id)
            val takeSnap = repository.getTakesSnapshot(prod.id)
            val scriptSnap = repository.getScriptSnapshot(prod.id)
            val sensorSnap = repository.getCustomSensorsSnapshot()

            val outcome = firebaseBridge.syncProductionToCloud(
                production = prodSnap,
                shots = shotSnap,
                takes = takeSnap,
                script = scriptSnap,
                customSensors = sensorSnap,
            )
            prefs.updateSyncStatus(System.currentTimeMillis(), outcome.message)
            _statusBanner.value = outcome.message
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
