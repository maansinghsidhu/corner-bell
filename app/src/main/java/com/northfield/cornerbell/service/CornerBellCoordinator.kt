package com.northfield.cornerbell.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.northfield.cornerbell.audio.CombatSoundEngine
import com.northfield.cornerbell.data.local.CornerBellDatabase
import com.northfield.cornerbell.data.local.CornerBellUserPrefs
import com.northfield.cornerbell.data.local.UserPreferencesDataStore
import com.northfield.cornerbell.data.local.toDomain
import com.northfield.cornerbell.data.local.toEntity
import com.northfield.cornerbell.domain.engine.DefaultCombatCatalog
import com.northfield.cornerbell.domain.engine.GeneratedCombo
import com.northfield.cornerbell.domain.engine.MarkovComboGenerator
import com.northfield.cornerbell.domain.engine.TimerEngineState
import com.northfield.cornerbell.domain.engine.TimerEvent
import com.northfield.cornerbell.domain.engine.TimerStateMachine
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.SessionSource
import com.northfield.cornerbell.domain.model.TimerPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class CornerBellCoordinator(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val db = CornerBellDatabase.getInstance(appContext)
    private val prefsStore = UserPreferencesDataStore(appContext)
    private val soundEngine = CombatSoundEngine(appContext)

    private val _timerState = MutableStateFlow(
        TimerStateMachine.loadPreset(DefaultCombatCatalog.defaultPresets.first()),
    )
    val timerState: StateFlow<TimerEngineState> = _timerState.asStateFlow()

    private val _activeDeck = MutableStateFlow(DefaultCombatCatalog.defaultDecks.first())
    val activeDeck: StateFlow<ComboDeck> = _activeDeck.asStateFlow()

    private val _currentCombo = MutableStateFlow(
        MarkovComboGenerator.generate(DefaultCombatCatalog.defaultDecks.first()),
    )
    val currentCombo: StateFlow<GeneratedCombo> = _currentCombo.asStateFlow()

    private val _combosCalledThisSession = MutableStateFlow(0)
    val combosCalledThisSession: StateFlow<Int> = _combosCalledThisSession.asStateFlow()

    private var userPrefs = CornerBellUserPrefs()
    private var tickJob: Job? = null
    private var initialized = false

    fun ensureInitialized() {
        if (initialized) return
        initialized = true
        scope.launch {
            db.ensureSeeded()
            soundEngine.initialize()
            val prefs = prefsStore.snapshot()
            userPrefs = prefs
            soundEngine.setDuckingEnabled(prefs.audioDuckingEnabled)

            val presets = db.dao().getAllPresets().map { it.toDomain() }
            val decks = db.dao().getAllDecks().map { it.toDomain() }
            val selectedPreset = presets.find { it.id == prefs.activePresetId }
                ?: DefaultCombatCatalog.defaultPresets.first()
            val selectedDeck = decks.find { it.id == prefs.activeDeckId }
                ?: DefaultCombatCatalog.defaultDecks.first()

            _activeDeck.value = selectedDeck
            if (_timerState.value.phase == TimerPhase.IDLE) {
                _timerState.value = TimerStateMachine.loadPreset(selectedPreset, selectedDeck.calloutIntervalMs)
                _currentCombo.value = MarkovComboGenerator.generate(selectedDeck)
            }

            prefsStore.prefsFlow.collect { latest ->
                userPrefs = latest
                soundEngine.setDuckingEnabled(latest.audioDuckingEnabled)
            }
        }
    }

    fun selectPreset(preset: RoundPreset) {
        val deck = _activeDeck.value
        stopLoop()
        _timerState.value = TimerStateMachine.loadPreset(preset, deck.calloutIntervalMs)
        _combosCalledThisSession.value = 0
        scope.launch { prefsStore.setActivePresetId(preset.id) }
    }

    fun selectDeck(deck: ComboDeck) {
        _activeDeck.value = deck
        _timerState.value = _timerState.value.copy(calloutIntervalMs = deck.calloutIntervalMs)
        _currentCombo.value = MarkovComboGenerator.generate(deck)
        scope.launch { prefsStore.setActiveDeckId(deck.id) }
    }

    fun startOrQuickStart(presetId: String? = null) {
        scope.launch {
            db.ensureSeeded()
            if (presetId != null) {
                val preset = db.dao().getAllPresets().map { it.toDomain() }.find { it.id == presetId }
                if (preset != null) {
                    _timerState.value = TimerStateMachine.loadPreset(preset, _activeDeck.value.calloutIntervalMs)
                    prefsStore.setActivePresetId(preset.id)
                }
            }
            val current = _timerState.value
            if (current.phase == TimerPhase.IDLE || current.phase == TimerPhase.COMPLETED) {
                val started = TimerStateMachine.start(current)
                _combosCalledThisSession.value = 0
                _timerState.value = started.state
                handleEvents(started.events)
                startLoop()
                startForegroundServiceIfNeeded()
            } else if (!current.isRunning) {
                _timerState.value = TimerStateMachine.resume(current)
                startLoop()
                startForegroundServiceIfNeeded()
            }
        }
    }

    fun toggleStartPause() {
        val current = _timerState.value
        when {
            current.phase == TimerPhase.IDLE || current.phase == TimerPhase.COMPLETED -> {
                val started = TimerStateMachine.start(current)
                _combosCalledThisSession.value = 0
                _timerState.value = started.state
                handleEvents(started.events)
                startLoop()
                startForegroundServiceIfNeeded()
            }
            current.isRunning -> {
                _timerState.value = TimerStateMachine.pause(current)
                stopLoop()
                soundEngine.stopSpeech()
                notifyServiceUpdate()
            }
            else -> {
                _timerState.value = TimerStateMachine.resume(current)
                startLoop()
                startForegroundServiceIfNeeded()
            }
        }
    }

    fun skipPhase() {
        val result = TimerStateMachine.skipPhase(_timerState.value)
        _timerState.value = result.state
        handleEvents(result.events)
        if (result.state.phase == TimerPhase.COMPLETED) {
            stopLoop()
            stopForegroundService()
        } else {
            notifyServiceUpdate()
        }
    }

    fun resetTimer() {
        stopLoop()
        soundEngine.stopSpeech()
        _timerState.value = TimerStateMachine.reset(_timerState.value)
        _combosCalledThisSession.value = 0
        stopForegroundService()
    }

    fun triggerManualComboPreview() {
        val next = MarkovComboGenerator.generate(_activeDeck.value)
        _currentCombo.value = next
        _combosCalledThisSession.value = _combosCalledThisSession.value + 1
        if (userPrefs.voiceCalloutsEnabled) {
            soundEngine.speakCombo(next.spokenPhrase)
        }
    }

    private fun startLoop() {
        if (tickJob?.isActive == true) return
        tickJob = scope.launch {
            var lastNanos = System.nanoTime()
            while (isActive && _timerState.value.isRunning) {
                delay(33L)
                val nowNanos = System.nanoTime()
                val deltaMicros = ((nowNanos - lastNanos) / 1_000L).coerceIn(1_000L, 250_000L)
                lastNanos = nowNanos

                val step = TimerStateMachine.advance(_timerState.value, deltaMicros)
                _timerState.value = step.state
                if (step.events.isNotEmpty()) {
                    handleEvents(step.events)
                }
                if (!step.state.isRunning) {
                    stopForegroundService()
                    break
                }
            }
        }
    }

    private fun stopLoop() {
        tickJob?.cancel()
        tickJob = null
    }

    private fun handleEvents(events: List<TimerEvent>) {
        for (event in events) {
            when (event) {
                is TimerEvent.PrepTick -> {
                    if (userPrefs.tempoBellEnabled) {
                        soundEngine.playTempoTick()
                    }
                }
                is TimerEvent.StartRoundBell -> {
                    soundEngine.playRoundBell()
                    val firstCombo = MarkovComboGenerator.generate(_activeDeck.value)
                    _currentCombo.value = firstCombo
                    if (userPrefs.voiceCalloutsEnabled) {
                        soundEngine.speakCombo(firstCombo.spokenPhrase)
                    }
                    notifyServiceUpdate()
                }
                is TimerEvent.ClapperWarning -> {
                    soundEngine.playClapperWarning()
                    notifyServiceUpdate()
                }
                is TimerEvent.RestBell -> {
                    soundEngine.playRoundBell()
                    notifyServiceUpdate()
                }
                is TimerEvent.TempoBellTick -> {
                    if (userPrefs.tempoBellEnabled) {
                        soundEngine.playTempoTick()
                    }
                }
                is TimerEvent.ComboCalloutCue -> {
                    val combo = MarkovComboGenerator.generate(_activeDeck.value)
                    _currentCombo.value = combo
                    _combosCalledThisSession.value = _combosCalledThisSession.value + 1
                    if (userPrefs.voiceCalloutsEnabled) {
                        soundEngine.speakCombo(combo.spokenPhrase)
                    }
                }
                TimerEvent.WorkoutCompleted -> {
                    logCompletedWorkout(_timerState.value)
                }
            }
        }
    }

    private fun logCompletedWorkout(state: TimerEngineState) {
        scope.launch(Dispatchers.IO) {
            val session = CampSession(
                id = "sess_${UUID.randomUUID().toString().take(8)}",
                timestampEpochMs = System.currentTimeMillis(),
                presetName = state.preset.name,
                discipline = state.preset.discipline,
                roundsCompleted = state.preset.rounds,
                totalWorkSeconds = (state.elapsedWorkMicros / 1_000_000L).toInt().coerceAtLeast(state.preset.roundSeconds),
                tempoBpm = state.preset.tempoBpm,
                rpe = 7,
                combosCalled = _combosCalledThisSession.value,
                notes = "Auto-logged from Console (${_activeDeck.value.name})",
                source = SessionSource.TIMER,
            )
            db.dao().upsertSession(session.toEntity())
        }
    }

    private fun startForegroundServiceIfNeeded() {
        runCatching {
            val intent = Intent(appContext, CornerBellService::class.java).apply {
                action = CornerBellService.ACTION_START_OR_UPDATE
            }
            ContextCompat.startForegroundService(appContext, intent)
        }
    }

    private fun notifyServiceUpdate() {
        runCatching {
            val intent = Intent(appContext, CornerBellService::class.java).apply {
                action = CornerBellService.ACTION_UPDATE_ONLY
            }
            appContext.startService(intent)
        }
    }

    private fun stopForegroundService() {
        runCatching {
            val intent = Intent(appContext, CornerBellService::class.java).apply {
                action = CornerBellService.ACTION_STOP
            }
            appContext.startService(intent)
        }
    }
}
