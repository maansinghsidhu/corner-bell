package com.northfield.cornerbell.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.cornerbell.CornerBellApplication
import com.northfield.cornerbell.data.billing.BillingEntitlementState
import com.northfield.cornerbell.data.billing.ProPlanTier
import com.northfield.cornerbell.data.local.CornerBellUserPrefs
import com.northfield.cornerbell.data.local.ThemeModePreference
import com.northfield.cornerbell.data.local.toDomain
import com.northfield.cornerbell.data.local.toEntity
import com.northfield.cornerbell.data.sync.CloudAccountStatus
import com.northfield.cornerbell.domain.engine.CsvAndImportSanitizer
import com.northfield.cornerbell.domain.engine.DefaultCombatCatalog
import com.northfield.cornerbell.domain.engine.GeneratedCombo
import com.northfield.cornerbell.domain.engine.TimerEngineState
import com.northfield.cornerbell.domain.model.AiCoachPlan
import com.northfield.cornerbell.domain.model.CampExportBundle
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.SessionSource
import com.northfield.cornerbell.domain.model.Stance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class ConsoleTab {
    CONSOLE,
    MATRIX,
    COMBOS,
    CAMP,
}

class CornerBellViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as CornerBellApplication
    private val dao = app.database.dao()
    private val prefsStore = app.prefsStore
    private val coordinator = app.coordinator
    private val billingManager = app.billingManager
    private val aiCoachRepository = app.aiCoachRepository
    private val cloudSyncRepository = app.cloudSyncRepository
    private val pdfExporter = app.pdfExporter

    val timerState: StateFlow<TimerEngineState> = coordinator.timerState
    val activeDeck: StateFlow<ComboDeck> = coordinator.activeDeck
    val currentCombo: StateFlow<GeneratedCombo> = coordinator.currentCombo
    val combosCalledCount: StateFlow<Int> = coordinator.combosCalledThisSession
    val billingState: StateFlow<BillingEntitlementState> = billingManager.state

    val userPrefs: StateFlow<CornerBellUserPrefs> = prefsStore.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CornerBellUserPrefs(),
    )

    val presets: StateFlow<List<RoundPreset>> = dao.observePresets()
        .map { list -> list.map { it.toDomain() }.ifEmpty { DefaultCombatCatalog.defaultPresets } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DefaultCombatCatalog.defaultPresets,
        )

    val decks: StateFlow<List<ComboDeck>> = dao.observeDecks()
        .map { list -> list.map { it.toDomain() }.ifEmpty { DefaultCombatCatalog.defaultDecks } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DefaultCombatCatalog.defaultDecks,
        )

    val campSessions: StateFlow<List<CampSession>> = dao.observeSessions()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _selectedTab = MutableStateFlow(
        runCatching {
            ConsoleTab.valueOf(savedStateHandle.get<String>(KEY_SELECTED_TAB) ?: ConsoleTab.CONSOLE.name)
        }.getOrDefault(ConsoleTab.CONSOLE),
    )
    val selectedTab: StateFlow<ConsoleTab> = _selectedTab.asStateFlow()

    private val _aiPlan = MutableStateFlow<AiCoachPlan?>(null)
    val aiPlan: StateFlow<AiCoachPlan?> = _aiPlan.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    private val _cloudStatus = MutableStateFlow(cloudSyncRepository.currentStatus())
    val cloudStatus: StateFlow<CloudAccountStatus> = _cloudStatus.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        coordinator.ensureInitialized()
        billingManager.startConnection()
        viewModelScope.launch {
            prefsStore.prefsFlow.collect { prefs ->
                billingManager.setDebugPreviewPro(prefs.debugProPreview)
            }
        }
    }

    fun selectTab(tab: ConsoleTab) {
        _selectedTab.value = tab
        savedStateHandle[KEY_SELECTED_TAB] = tab.name
    }

    fun toggleStartPause() = coordinator.toggleStartPause()

    fun skipPhase() = coordinator.skipPhase()

    fun resetTimer() = coordinator.resetTimer()

    fun previewNextCombo() = coordinator.triggerManualComboPreview()

    fun quickStartPreset(presetId: String) = coordinator.startOrQuickStart(presetId)

    fun selectPreset(preset: RoundPreset) {
        if (preset.isPyramid && !billingState.value.isProActive) {
            _snackbarMessage.value = "Tempo Pyramid presets require CornerBell Pro."
            return
        }
        coordinator.selectPreset(preset)
        _selectedTab.value = ConsoleTab.CONSOLE
    }

    fun selectDeck(deck: ComboDeck) {
        if (deck.isProOnly && !billingState.value.isProActive) {
            _snackbarMessage.value = "Unlock Pro to activate Pro discipline decks."
            return
        }
        coordinator.selectDeck(deck)
    }

    fun saveCustomPreset(
        name: String,
        discipline: Discipline,
        rounds: Int,
        roundSeconds: Int,
        restSeconds: Int,
        prepSeconds: Int,
        tempoBpm: Int,
        isPyramid: Boolean,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val preset = RoundPreset(
                id = "custom_preset_${UUID.randomUUID().toString().take(8)}",
                name = name.trim().ifBlank { "Custom ${discipline.name}" }.take(36),
                discipline = discipline,
                rounds = rounds.coerceIn(1, 15),
                roundSeconds = roundSeconds.coerceIn(15, 600),
                restSeconds = restSeconds.coerceIn(0, 180),
                prepSeconds = prepSeconds.coerceIn(0, 30),
                warningSeconds = 10,
                tempoBpm = tempoBpm.coerceIn(0, 60),
                isPyramid = isPyramid && billingState.value.isProActive,
                isBuiltIn = false,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertPreset(preset.toEntity())
            coordinator.selectPreset(preset)
            selectTab(ConsoleTab.CONSOLE)
            _snackbarMessage.value = "Loaded preset: ${preset.name}"
        }
    }

    fun deleteCustomPreset(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCustomPreset(id)
        }
    }

    fun saveCustomDeck(
        name: String,
        stance: Stance,
        discipline: Discipline,
        calloutIntervalMs: Long,
        defenseProbability: Float,
        weights: Map<String, Int>,
    ): Boolean {
        val customCount = decks.value.count { !it.isBuiltIn }
        if (customCount >= 2 && !billingState.value.isProActive) {
            _snackbarMessage.value = "Free tier includes 2 custom combo decks. Unlock Pro for unlimited banks."
            return false
        }
        viewModelScope.launch(Dispatchers.IO) {
            val deck = ComboDeck(
                id = "custom_deck_${UUID.randomUUID().toString().take(8)}",
                name = name.trim().ifBlank { "Custom ${stance.name} Deck" }.take(34),
                stance = stance,
                discipline = discipline,
                calloutIntervalMs = calloutIntervalMs.coerceIn(1800L, 8000L),
                strikeWeights = weights.ifEmpty { DefaultCombatCatalog.defaultDecks.first().strikeWeights },
                defenseProbability = defenseProbability.coerceIn(0.05f, 0.70f),
                minComboLength = 2,
                maxComboLength = 4,
                isBuiltIn = false,
                isProOnly = false,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertDeck(deck.toEntity())
            coordinator.selectDeck(deck)
            _snackbarMessage.value = "Saved & activated deck: ${deck.name}"
        }
        return true
    }

    fun updateActiveDeckTuning(
        calloutIntervalMs: Long,
        defenseProbability: Float,
    ) {
        val current = activeDeck.value
        val updated = current.copy(
            calloutIntervalMs = calloutIntervalMs.coerceIn(1800L, 8000L),
            defenseProbability = defenseProbability.coerceIn(0.05f, 0.70f),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        coordinator.selectDeck(updated)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertDeck(updated.toEntity())
        }
    }

    fun deleteCustomDeck(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCustomDeck(id)
        }
    }

    fun generateAiCoachPlan(
        notes: String,
        discipline: Discipline,
        stance: Stance,
        bitmap: Bitmap? = null,
    ) {
        viewModelScope.launch {
            _isGeneratingAi.value = true
            val plan = aiCoachRepository.generateCampPlan(notes, discipline, stance, bitmap)
            _aiPlan.value = plan
            _isGeneratingAi.value = false
        }
    }

    fun applyAiCoachPlan(plan: AiCoachPlan): Boolean {
        if (!billingState.value.isProActive) {
            _snackbarMessage.value = "Unlock CornerBell Pro to save & run AI Coach Fight-Camp Plans."
            return false
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertPreset(plan.preset.toEntity())
            dao.upsertDeck(plan.comboDeck.toEntity())
            coordinator.selectDeck(plan.comboDeck)
            coordinator.selectPreset(plan.preset)
            _snackbarMessage.value = "AI Plan loaded: ${plan.title}"
            _selectedTab.value = ConsoleTab.CONSOLE
        }
        return true
    }

    fun logManualSession(
        presetName: String,
        discipline: Discipline,
        roundsCompleted: Int,
        durationMinutes: Int,
        tempoBpm: Int,
        rpe: Int,
        notes: String,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val session = CampSession(
                id = "sess_${UUID.randomUUID().toString().take(8)}",
                timestampEpochMs = System.currentTimeMillis(),
                presetName = presetName.trim().ifBlank { "Manual Sparring Log" },
                discipline = discipline,
                roundsCompleted = roundsCompleted.coerceIn(1, 20),
                totalWorkSeconds = (durationMinutes.coerceIn(1, 180)) * 60,
                tempoBpm = tempoBpm.coerceIn(0, 80),
                rpe = rpe.coerceIn(1, 10),
                combosCalled = roundsCompleted * 8,
                notes = notes.trim(),
                source = SessionSource.MANUAL,
            )
            dao.upsertSession(session.toEntity())
            _snackbarMessage.value = "Logged ${session.roundsCompleted} rounds (${session.presetName})"
        }
    }

    fun deleteSession(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSession(id)
        }
    }

    fun exportCsvAndShare() {
        viewModelScope.launch {
            val csv = CsvAndImportSanitizer.exportSessionsCsv(campSessions.value)
            shareTextFile("cornerbell-camp-log.csv", "text/csv", csv)
        }
    }

    fun exportJsonAndShare() {
        viewModelScope.launch {
            val bundle = CampExportBundle(
                exportedAtEpochMs = System.currentTimeMillis(),
                presets = presets.value.filter { !it.isBuiltIn },
                decks = decks.value.filter { !it.isBuiltIn },
                sessions = campSessions.value,
            )
            val raw = CsvAndImportSanitizer.exportBundleJson(bundle)
            shareTextFile("cornerbell-backup.json", "application/json", raw)
        }
    }

    fun importJsonBundle(rawJson: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = CsvAndImportSanitizer.parseValidatedExportBundle(rawJson)
            parsed.onSuccess { bundle ->
                if (bundle.presets.isNotEmpty()) dao.upsertPresets(bundle.presets.map { it.toEntity() })
                if (bundle.decks.isNotEmpty()) dao.upsertDecks(bundle.decks.map { it.toEntity() })
                if (bundle.sessions.isNotEmpty()) dao.upsertSessions(bundle.sessions.map { it.toEntity() })
                _snackbarMessage.value = "Imported ${bundle.sessions.size} camp logs and ${bundle.decks.size} decks."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Import rejected."
            }
        }
    }

    fun exportReadinessPdf(): Boolean {
        if (!billingState.value.isProActive) {
            _snackbarMessage.value = "Readiness PDF export requires CornerBell Pro."
            return false
        }
        viewModelScope.launch {
            val result = pdfExporter.exportReadinessReport(campSessions.value)
            result.onSuccess { file ->
                shareBinaryFile(file, "application/pdf")
                _snackbarMessage.value = "Generated Readiness PDF (${file.name})"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "PDF export failed."
            }
        }
        return true
    }

    private suspend fun shareTextFile(fileName: String, mimeType: String, content: String) {
        val file = withContext(Dispatchers.IO) {
            val dir = File(app.cacheDir, "exports").apply { mkdirs() }
            File(dir, fileName).apply { writeText(content, Charsets.UTF_8) }
        }
        shareBinaryFile(file, mimeType)
        _snackbarMessage.value = "Exported $fileName"
    }

    private fun shareBinaryFile(file: File, mimeType: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(Intent.createChooser(intent, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun setVoiceCalloutsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setVoiceCalloutsEnabled(enabled) }
    }

    fun setAudioDuckingEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setAudioDuckingEnabled(enabled) }
    }

    fun setTempoBellEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setTempoBellEnabled(enabled) }
    }

    fun setGloveTapAnywhereEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setGloveTapAnywhereEnabled(enabled) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setUseDynamicColor(enabled) }
    }

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setDebugProPreview(enabled)
            billingManager.setDebugPreviewPro(enabled)
            _snackbarMessage.value = if (enabled) {
                "Debug Pro Preview enabled."
            } else {
                "Debug Pro Preview disabled."
            }
        }
    }

    fun refreshBillingOnResume() = billingManager.refreshOnResume()

    fun purchasePlan(activity: Activity, plan: ProPlanTier) = billingManager.launchPurchase(activity, plan)

    fun restorePurchases() = billingManager.restorePurchases()

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = cloudSyncRepository.signInWithGoogle(activity)
            res.onSuccess { status ->
                _cloudStatus.value = status
                _snackbarMessage.value = "Signed in as ${status.email ?: status.uid}"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Sign-in unavailable."
            }
        }
    }

    fun signOut() {
        cloudSyncRepository.signOut()
        _cloudStatus.value = cloudSyncRepository.currentStatus()
        _snackbarMessage.value = "Signed out."
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            val outcome = cloudSyncRepository.pushCampData(
                presets = presets.value,
                decks = decks.value,
                sessions = campSessions.value,
            )
            if (outcome.success) {
                val (pulledPresets, pulledDecks, pulledSessions) = cloudSyncRepository.pullCampData()
                withContext(Dispatchers.IO) {
                    if (pulledPresets.isNotEmpty()) dao.upsertPresets(pulledPresets.map { it.toEntity() })
                    if (pulledDecks.isNotEmpty()) dao.upsertDecks(pulledDecks.map { it.toEntity() })
                    if (pulledSessions.isNotEmpty()) dao.upsertSessions(pulledSessions.map { it.toEntity() })
                }
                prefsStore.recordCloudSync(
                    System.currentTimeMillis(),
                    _cloudStatus.value.email.orEmpty(),
                )
            }
            _isSyncing.value = false
            _snackbarMessage.value = outcome.message
        }
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
        billingManager.clearStatusMessage()
    }

    companion object {
        private const val KEY_SELECTED_TAB = "selected_tab"
    }
}
