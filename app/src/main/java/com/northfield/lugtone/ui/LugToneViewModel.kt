package com.northfield.lugtone.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.lugtone.data.ai.AiTuningAdvice
import com.northfield.lugtone.data.ai.LugToneAiAdvisor
import com.northfield.lugtone.data.audio.AudioCaptureEngine
import com.northfield.lugtone.data.billing.BillingUiState
import com.northfield.lugtone.data.billing.PlayBillingEntitlementRepository
import com.northfield.lugtone.data.billing.ProPlan
import com.northfield.lugtone.data.export.PdfTuningCardWriter
import com.northfield.lugtone.data.local.LugToneDatabase
import com.northfield.lugtone.data.local.LugTonePreferencesRepository
import com.northfield.lugtone.data.local.UserPreferences
import com.northfield.lugtone.data.repository.KitRepository
import com.northfield.lugtone.data.sync.CloudAccountState
import com.northfield.lugtone.data.sync.CloudKitVaultRepository
import com.northfield.lugtone.domain.dsp.BesselModeAnalyzer
import com.northfield.lugtone.domain.export.CsvAndReportExporter
import com.northfield.lugtone.domain.model.BesselAnalysisResult
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.HeadDriftLog
import com.northfield.lugtone.domain.model.HeadSide
import com.northfield.lugtone.domain.model.KitIntervalRow
import com.northfield.lugtone.domain.model.ShellType
import com.northfield.lugtone.domain.tuning.DrumIntervalEngine
import com.northfield.lugtone.domain.tuning.StarPatternSequencer
import com.northfield.lugtone.domain.tuning.StarSequenceStatus
import com.northfield.lugtone.ui.haptics.LugLockHaptics
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

data class LugToneUiState(
    val kits: List<DrumKit> = emptyList(),
    val activeKit: DrumKit? = null,
    val activeShell: DrumShell? = null,
    val headSide: HeadSide = HeadSide.BATTER,
    val starStatus: StarSequenceStatus? = null,
    val intervalRows: List<KitIntervalRow> = emptyList(),
    val driftLogs: List<HeadDriftLog> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val isListeningMic: Boolean = false,
    val liveAnalysis: BesselAnalysisResult? = null,
    val isAiAnalyzing: Boolean = false,
    val aiAdvice: AiTuningAdvice? = null,
    val pendingShortcutShell: String? = null,
    val feedbackBanner: String? = null,
) {
    val isPro: Boolean get() = billing.isPro
}

class LugToneViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val kitRepository: KitRepository = KitRepository(
        LugToneDatabase.getInstance(application).lugToneDao(),
    ),
    private val preferencesRepository: LugTonePreferencesRepository = LugTonePreferencesRepository(application),
    private val billingRepository: PlayBillingEntitlementRepository = PlayBillingEntitlementRepository(
        application,
        preferencesRepository,
    ),
    private val aiAdvisor: LugToneAiAdvisor = LugToneAiAdvisor(application),
    private val cloudVaultRepository: CloudKitVaultRepository = CloudKitVaultRepository(application),
    private val audioEngine: AudioCaptureEngine = AudioCaptureEngine(),
) : AndroidViewModel(application) {

    private val headSideFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_HEAD_SIDE)?.let {
            runCatching { HeadSide.valueOf(it) }.getOrNull()
        } ?: HeadSide.BATTER,
    )
    private val starStepFlow = MutableStateFlow(savedStateHandle.get<Int>(KEY_STAR_STEP) ?: 0)
    private val micListeningFlow = MutableStateFlow(false)
    private val liveAnalysisFlow = MutableStateFlow<BesselAnalysisResult?>(null)
    private val aiAnalyzingFlow = MutableStateFlow(false)
    private val aiAdviceFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_AI_ADVICE_JSON)?.let {
            runCatching { Json.decodeFromString(AiTuningAdvice.serializer(), it) }.getOrNull()
        },
    )
    private val pendingShortcutFlow = MutableStateFlow(savedStateHandle.get<String>(KEY_PENDING_SHORTCUT))
    private val feedbackBannerFlow = MutableStateFlow<String?>(null)

    private var micJob: Job? = null
    private var lastLockedLugKey: String? = null

    private val coreFlow = combine(
        kitRepository.kitsFlow,
        kitRepository.driftLogsFlow,
        preferencesRepository.preferencesFlow,
        billingRepository.billingState,
        cloudVaultRepository.accountState,
    ) { kits, logs, prefs, billing, cloud ->
        CoreSnapshot(kits, logs, prefs, billing, cloud)
    }

    private val sessionFlow = combine(
        headSideFlow,
        starStepFlow,
        micListeningFlow,
        liveAnalysisFlow,
        aiAnalyzingFlow,
    ) { side, step, listening, analysis, aiBusy ->
        SessionSnapshot(side, step, listening, analysis, aiBusy)
    }

    val uiState: StateFlow<LugToneUiState> = combine(
        coreFlow,
        sessionFlow,
        aiAdviceFlow,
        pendingShortcutFlow,
        feedbackBannerFlow,
    ) { core, session, advice, pendingShortcut, banner ->
        val activeKit = core.kits.firstOrNull { it.id == core.prefs.activeKitId }
            ?: core.kits.firstOrNull()
        val activeShell = activeKit?.shells?.firstOrNull { it.id == core.prefs.activeShellId }
            ?: activeKit?.shells?.firstOrNull()

        val starStatus = activeShell?.let { shell ->
            StarPatternSequencer.evaluate(
                lugsHz = shell.lugsFor(session.headSide),
                targetHz = shell.targetHzFor(session.headSide),
                currentStep = session.starStep,
            )
        }

        val intervalRows = activeKit?.let { kit ->
            DrumIntervalEngine.computeKitIntervals(kit.shells, core.prefs.a4ReferenceHz)
        }.orEmpty()

        LugToneUiState(
            kits = core.kits,
            activeKit = activeKit,
            activeShell = activeShell,
            headSide = session.headSide,
            starStatus = starStatus,
            intervalRows = intervalRows,
            driftLogs = core.logs,
            preferences = core.prefs,
            billing = core.billing,
            cloudAccount = core.cloud,
            isListeningMic = session.isListeningMic,
            liveAnalysis = session.liveAnalysis,
            isAiAnalyzing = session.aiBusy,
            aiAdvice = advice,
            pendingShortcutShell = pendingShortcut,
            feedbackBanner = banner ?: core.billing.statusMessage ?: core.cloud.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LugToneUiState(),
    )

    init {
        viewModelScope.launch {
            kitRepository.ensureDefaultKitSeeded()
        }
    }

    fun selectKit(kitId: String) {
        val kit = uiState.value.kits.firstOrNull { it.id == kitId } ?: return
        val firstShell = kit.shells.firstOrNull()?.id ?: ""
        updateStarStep(0)
        viewModelScope.launch {
            preferencesRepository.setActiveSelection(kit.id, firstShell)
        }
    }

    fun selectShell(shellId: String) {
        val kit = uiState.value.activeKit ?: return
        if (kit.shells.none { it.id == shellId }) return
        updateStarStep(0)
        liveAnalysisFlow.value = null
        viewModelScope.launch {
            preferencesRepository.setActiveSelection(kit.id, shellId)
        }
    }

    fun queueShortcutNavigation(rawShellType: String) {
        savedStateHandle[KEY_PENDING_SHORTCUT] = rawShellType
        pendingShortcutFlow.value = rawShellType
    }

    fun consumeShortcutNavigation() {
        val raw = pendingShortcutFlow.value ?: return
        savedStateHandle[KEY_PENDING_SHORTCUT] = null
        pendingShortcutFlow.value = null
        handleShortcutShellType(raw)
    }

    fun handleShortcutShellType(rawShellType: String) {
        val targetType = when (rawShellType.lowercase()) {
            "snare" -> ShellType.SNARE
            "kick" -> ShellType.KICK
            "tom" -> ShellType.RACK_TOM
            else -> return
        }
        val kit = uiState.value.activeKit ?: uiState.value.kits.firstOrNull() ?: return
        val match = kit.shells.firstOrNull { it.shellType == targetType } ?: return
        selectShell(match.id)
    }

    fun setHeadSide(side: HeadSide) {
        savedStateHandle[KEY_HEAD_SIDE] = side.name
        headSideFlow.value = side
        updateStarStep(0)
    }

    fun selectLug(lugIndex: Int) {
        val shell = uiState.value.activeShell ?: return
        val order = StarPatternSequencer.sequenceFor(shell.lugCount)
        val step = order.indexOf(lugIndex).takeIf { it >= 0 } ?: 0
        updateStarStep(step)
    }

    fun advanceStarStep() {
        val shell = uiState.value.activeShell ?: return
        val side = headSideFlow.value
        val next = StarPatternSequencer.nextRecommendedStep(
            lugsHz = shell.lugsFor(side),
            targetHz = shell.targetHzFor(side),
            currentStep = starStepFlow.value,
        )
        updateStarStep(next)
    }

    private fun updateStarStep(step: Int) {
        savedStateHandle[KEY_STAR_STEP] = step
        starStepFlow.value = step
    }

    fun toggleMicListening(hasPermission: Boolean) {
        if (micListeningFlow.value) {
            stopMicListening()
            return
        }
        if (!hasPermission) {
            feedbackBannerFlow.value = "Grant microphone permission to analyze live drum strikes."
            return
        }
        micListeningFlow.value = true
        micJob?.cancel()
        micJob = viewModelScope.launch {
            audioEngine.observePitch(
                targetHzProvider = {
                    val s = uiState.value.activeShell
                    s?.targetHzFor(headSideFlow.value) ?: 215.0
                },
                bandLockProvider = { uiState.value.activeShell?.bandLockEnabled ?: true },
                bandWidthProvider = { uiState.value.activeShell?.bandHalfWidthHz ?: 35.0 },
            ).collect { result ->
                liveAnalysisFlow.value = result
                if (result.isSignalPresent && result.confidence >= 0.35) {
                    val shell = uiState.value.activeShell ?: return@collect
                    val activeLug = uiState.value.starStatus?.activeLugIndex ?: 0
                    recordLugPitchInternal(shell, headSideFlow.value, activeLug, result.detectedPitchHz)
                }
            }
        }
    }

    fun stopMicListening() {
        micJob?.cancel()
        micJob = null
        micListeningFlow.value = false
    }

    /**
     * Synthesizes a damped circular-membrane strike and runs it through BesselModeAnalyzer,
     * updating the active lug so offline users and QA tests exercise real DSP analysis.
     */
    fun strikeActiveLugSample(exactTargetHit: Boolean = false) {
        val shell = uiState.value.activeShell ?: return
        val side = headSideFlow.value
        val targetHz = shell.targetHzFor(side)
        val lugIdx = uiState.value.starStatus?.activeLugIndex ?: 0
        val offset = if (exactTargetHit) 0.2 else ((lugIdx % 3) - 1) * 0.4
        val simulatedLugHz = (targetHz + offset).coerceIn(45.0, 460.0)
        val fundamentalHz = (simulatedLugHz / BesselModeAnalyzer.IDEAL_BESSEL_11_OVER_01).coerceAtLeast(35.0)

        val pcm = BesselModeAnalyzer.synthesizeStrikePcm(
            fundamentalHz = fundamentalHz,
            lugEdgeHz = simulatedLugHz,
        )
        val analysis = BesselModeAnalyzer.analyzePcm(
            samples = pcm,
            targetHz = targetHz,
            bandLockEnabled = shell.bandLockEnabled,
            bandHalfWidthHz = shell.bandHalfWidthHz,
        )
        liveAnalysisFlow.value = analysis
        val measured = if (analysis.isSignalPresent) analysis.detectedPitchHz else simulatedLugHz
        viewModelScope.launch {
            recordLugPitchInternal(shell, side, lugIdx, measured)
        }
    }

    fun setManualLugHz(lugIndex: Int, hz: Double) {
        val shell = uiState.value.activeShell ?: return
        val side = headSideFlow.value
        val clamped = hz.coerceIn(35.0, 500.0)
        viewModelScope.launch {
            recordLugPitchInternal(shell, side, lugIndex, clamped)
        }
    }

    private suspend fun recordLugPitchInternal(
        shell: DrumShell,
        side: HeadSide,
        lugIndex: Int,
        hz: Double,
    ) {
        val rounded = Math.round(hz * 10.0) / 10.0
        kitRepository.updateLugMeasurement(shell, side, lugIndex, rounded)
        val target = shell.targetHzFor(side)
        val locked = StarPatternSequencer.isWithinLockTolerance(rounded, target)
        val key = "${shell.id}_${side.name}_$lugIndex"
        if (locked && uiState.value.preferences.hapticLockEnabled && lastLockedLugKey != key) {
            lastLockedLugKey = key
            LugLockHaptics.triggerLockPulse(getApplication())
        } else if (!locked && lastLockedLugKey == key) {
            lastLockedLugKey = null
        }
    }

    fun clearCurrentHeadLugs() {
        val shell = uiState.value.activeShell ?: return
        val side = headSideFlow.value
        lastLockedLugKey = null
        liveAnalysisFlow.value = null
        viewModelScope.launch {
            kitRepository.clearLugs(shell, side)
        }
    }

    fun adjustTargetHz(deltaHz: Double) {
        val shell = uiState.value.activeShell ?: return
        val side = headSideFlow.value
        val current = shell.targetHzFor(side)
        val next = (current + deltaHz).coerceIn(45.0, 440.0)
        viewModelScope.launch {
            if (side == HeadSide.BATTER) {
                kitRepository.updateShellConfig(shell, batterTargetHz = next)
            } else {
                kitRepository.updateShellConfig(shell, resoTargetHz = next)
            }
        }
    }

    fun setLugCount(count: Int) {
        val shell = uiState.value.activeShell ?: return
        starStepFlow.value = 0
        viewModelScope.launch {
            kitRepository.updateShellConfig(shell, lugCount = count)
        }
    }

    fun setBandLock(enabled: Boolean) {
        val shell = uiState.value.activeShell ?: return
        viewModelScope.launch {
            kitRepository.updateShellConfig(shell, bandLockEnabled = enabled)
        }
    }

    fun createNewKit(name: String, venue: String, genre: GenrePreset) {
        viewModelScope.launch {
            val res = kitRepository.createKit(name, venue, genre, uiState.value.isPro)
            res.onSuccess { newId ->
                feedbackBannerFlow.value = "Created kit: ${name.ifBlank { "Custom Kit" }}"
                preferencesRepository.setActiveSelection(newId, "${newId}_snare")
            }.onFailure { err ->
                feedbackBannerFlow.value = err.message
            }
        }
    }

    fun deleteKit(kitId: String) {
        viewModelScope.launch {
            kitRepository.deleteKit(kitId)
            kitRepository.ensureDefaultKitSeeded()
            feedbackBannerFlow.value = "Kit removed."
        }
    }

    fun logHeadDrift(headBrandModel: String, notes: String) {
        val shell = uiState.value.activeShell ?: return
        val target = shell.batterTargetHz
        val measured = shell.batterLugsHz.filterNotNull()
        val avgDelta = if (measured.isNotEmpty()) {
            measured.average() - target
        } else {
            0.0
        }
        viewModelScope.launch {
            kitRepository.addHeadDriftLog(
                shell = shell,
                headBrandModel = headBrandModel,
                avgDeltaHz = Math.round(avgDelta * 10.0) / 10.0,
                notes = notes,
            )
            feedbackBannerFlow.value = "Logged head drift for ${shell.name}."
        }
    }

    fun analyzeKitWithAi(genre: GenrePreset, userNotes: String, headPhoto: Bitmap?) {
        val kit = uiState.value.activeKit ?: return
        viewModelScope.launch {
            aiAnalyzingFlow.value = true
            val advice = aiAdvisor.analyzeKit(kit, genre, userNotes, headPhoto)
            savedStateHandle[KEY_AI_ADVICE_JSON] = Json.encodeToString(AiTuningAdvice.serializer(), advice)
            aiAdviceFlow.value = advice
            aiAnalyzingFlow.value = false
        }
    }

    fun applyAiAdvice() {
        val kit = uiState.value.activeKit ?: return
        val advice = aiAdviceFlow.value ?: return
        val map = advice.recommendations.associate { rec ->
            rec.shellId to (rec.batterHz to rec.resoHz)
        }
        viewModelScope.launch {
            kitRepository.applyShellTargets(kit, map)
            feedbackBannerFlow.value = "Applied AI targets to ${kit.name}."
        }
    }

    fun buildKitCsv(): String {
        val kit = uiState.value.activeKit ?: return ""
        return CsvAndReportExporter.exportKitCsv(kit, uiState.value.intervalRows)
    }

    fun buildKitPlainText(): String {
        val kit = uiState.value.activeKit ?: return ""
        return CsvAndReportExporter.exportKitPlainText(kit, uiState.value.intervalRows)
    }

    suspend fun exportPdfFile(): Result<File> {
        val kit = uiState.value.activeKit
            ?: return Result.failure(IllegalStateException("No active kit"))
        return PdfTuningCardWriter.writeKitPdf(getApplication(), kit, uiState.value.intervalRows)
    }

    fun exportJsonBackup(): String = CsvAndReportExporter.encodeBackupJson(uiState.value.kits, uiState.value.driftLogs)

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch {
            CsvAndReportExporter.decodeBackupJson(rawJson)
                .onSuccess { payload ->
                    kitRepository.restoreFromBackup(payload)
                    feedbackBannerFlow.value = "Restored ${payload.kits.size} kit(s) from backup."
                }
                .onFailure { err ->
                    feedbackBannerFlow.value = err.message ?: "Invalid backup JSON."
                }
        }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan) {
        billingRepository.launchPurchaseFlow(activity, plan)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun onResumeBillingRefresh() {
        billingRepository.refreshPurchases()
    }

    fun setProPreview(enabled: Boolean) {
        viewModelScope.launch {
            billingRepository.setProPreviewEnabled(enabled)
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudVaultRepository.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        cloudVaultRepository.signOut()
    }

    fun syncCloudVault() {
        viewModelScope.launch {
            cloudVaultRepository.syncToCloudVault(
                kits = uiState.value.kits,
                driftLogs = uiState.value.driftLogs,
                preferences = uiState.value.preferences,
                latestAdvice = aiAdviceFlow.value,
            )
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColorEnabled(enabled) }
    }

    fun setHapticLock(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticLockEnabled(enabled) }
    }

    fun setA4Reference(hz: Double) {
        viewModelScope.launch { preferencesRepository.setA4ReferenceHz(hz) }
    }

    fun clearBanner() {
        feedbackBannerFlow.value = null
        billingRepository.clearStatusMessage()
    }

    override fun onCleared() {
        stopMicListening()
        super.onCleared()
    }

    private data class CoreSnapshot(
        val kits: List<DrumKit>,
        val logs: List<HeadDriftLog>,
        val prefs: UserPreferences,
        val billing: BillingUiState,
        val cloud: CloudAccountState,
    )

    private data class SessionSnapshot(
        val headSide: HeadSide,
        val starStep: Int,
        val isListeningMic: Boolean,
        val liveAnalysis: BesselAnalysisResult?,
        val aiBusy: Boolean,
    )

    companion object {
        private const val KEY_HEAD_SIDE = "head_side"
        private const val KEY_STAR_STEP = "star_step"
        private const val KEY_AI_ADVICE_JSON = "ai_advice_json"
        private const val KEY_PENDING_SHORTCUT = "pending_shortcut"
    }
}
