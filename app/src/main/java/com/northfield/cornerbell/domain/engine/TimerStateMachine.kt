package com.northfield.cornerbell.domain.engine

import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.TimerPhase
import kotlin.math.ceil
import kotlin.math.roundToInt

sealed interface TimerEvent {
    data class PrepTick(val secondsRemaining: Int) : TimerEvent
    data class StartRoundBell(val roundNumber: Int) : TimerEvent
    data class ClapperWarning(val roundNumber: Int) : TimerEvent
    data class RestBell(val completedRound: Int) : TimerEvent
    data class TempoBellTick(val beatIndex: Int, val effectiveBpm: Int) : TimerEvent
    data class ComboCalloutCue(val cueIndex: Int) : TimerEvent
    data object WorkoutCompleted : TimerEvent
}

data class TimerEngineState(
    val preset: RoundPreset,
    val phase: TimerPhase = TimerPhase.IDLE,
    val currentRound: Int = 1,
    val remainingMicros: Long = preset.roundSeconds * MICROS_PER_SECOND,
    val phaseTotalMicros: Long = preset.roundSeconds * MICROS_PER_SECOND,
    val isRunning: Boolean = false,
    val elapsedWorkMicros: Long = 0L,
    val tempoElapsedMicros: Long = 0L,
    val tempoBeatIndex: Int = 0,
    val comboElapsedMicros: Long = 0L,
    val comboCueIndex: Int = 0,
    val warningFiredForRound: Boolean = false,
    val calloutIntervalMs: Long = 3500L,
) {
    val remainingSecondsCeil: Int
        get() = ceil(remainingMicros.coerceAtLeast(0L).toDouble() / MICROS_PER_SECOND).toInt()

    val progressFraction: Float
        get() = if (phaseTotalMicros <= 0L) {
            0f
        } else {
            (1f - (remainingMicros.toFloat() / phaseTotalMicros.toFloat())).coerceIn(0f, 1f)
        }

    val effectiveTempoBpm: Int
        get() = TimerStateMachine.effectiveTempoBpmForRound(
            baseBpm = preset.tempoBpm,
            roundIndex = currentRound,
            totalRounds = preset.rounds,
            isPyramid = preset.isPyramid,
        )

    val tempoPulseProgress: Float
        get() {
            val bpm = effectiveTempoBpm
            if (bpm <= 0 || !isWorkPhase(phase)) return 0f
            val periodMicros = (60_000_000L / bpm).coerceAtLeast(100_000L)
            return ((tempoElapsedMicros % periodMicros).toFloat() / periodMicros.toFloat()).coerceIn(0f, 1f)
        }

    companion object {
        const val MICROS_PER_SECOND = 1_000_000L

        fun isWorkPhase(phase: TimerPhase): Boolean =
            phase == TimerPhase.ROUND || phase == TimerPhase.WARNING_10S
    }
}

data class TimerStepResult(
    val state: TimerEngineState,
    val events: List<TimerEvent>,
)

object TimerStateMachine {
    private const val MICROS_PER_SECOND = TimerEngineState.MICROS_PER_SECOND
    private const val MICROS_PER_MILLI = 1_000L
    private const val MICROS_PER_MINUTE = 60_000_000L

    fun loadPreset(
        preset: RoundPreset,
        calloutIntervalMs: Long = 3500L,
    ): TimerEngineState = TimerEngineState(
        preset = preset,
        phase = TimerPhase.IDLE,
        currentRound = 1,
        remainingMicros = preset.roundSeconds * MICROS_PER_SECOND,
        phaseTotalMicros = preset.roundSeconds * MICROS_PER_SECOND,
        isRunning = false,
        calloutIntervalMs = calloutIntervalMs.coerceIn(1500L, 12000L),
    )

    fun start(state: TimerEngineState): TimerStepResult {
        val preset = state.preset
        return if (preset.prepSeconds > 0) {
            val prepMicros = preset.prepSeconds * MICROS_PER_SECOND
            TimerStepResult(
                state = state.copy(
                    phase = TimerPhase.PREP,
                    currentRound = 1,
                    remainingMicros = prepMicros,
                    phaseTotalMicros = prepMicros,
                    isRunning = true,
                    elapsedWorkMicros = 0L,
                    tempoElapsedMicros = 0L,
                    tempoBeatIndex = 0,
                    comboElapsedMicros = 0L,
                    comboCueIndex = 0,
                    warningFiredForRound = false,
                ),
                events = emptyList(),
            )
        } else {
            val roundMicros = preset.roundSeconds * MICROS_PER_SECOND
            val initialPhase = initialWorkPhase(roundMicros, preset.warningSeconds)
            val events = buildList {
                add(TimerEvent.StartRoundBell(1))
                if (initialPhase == TimerPhase.WARNING_10S) {
                    add(TimerEvent.ClapperWarning(1))
                }
            }
            TimerStepResult(
                state = state.copy(
                    phase = initialPhase,
                    currentRound = 1,
                    remainingMicros = roundMicros,
                    phaseTotalMicros = roundMicros,
                    isRunning = true,
                    elapsedWorkMicros = 0L,
                    tempoElapsedMicros = 0L,
                    tempoBeatIndex = 0,
                    comboElapsedMicros = 0L,
                    comboCueIndex = 0,
                    warningFiredForRound = initialPhase == TimerPhase.WARNING_10S,
                ),
                events = events,
            )
        }
    }

    fun pause(state: TimerEngineState): TimerEngineState =
        if (state.phase == TimerPhase.IDLE || state.phase == TimerPhase.COMPLETED) {
            state
        } else {
            state.copy(isRunning = false)
        }

    fun resume(state: TimerEngineState): TimerEngineState =
        if (state.phase == TimerPhase.IDLE || state.phase == TimerPhase.COMPLETED) {
            state
        } else {
            state.copy(isRunning = true)
        }

    fun reset(state: TimerEngineState): TimerEngineState =
        loadPreset(state.preset, state.calloutIntervalMs)

    fun skipPhase(state: TimerEngineState): TimerStepResult {
        if (state.phase == TimerPhase.IDLE) {
            return start(state)
        }
        if (state.phase == TimerPhase.COMPLETED) {
            return TimerStepResult(state, emptyList())
        }
        val events = mutableListOf<TimerEvent>()
        val next = transitionNextPhase(state.copy(remainingMicros = 0L), events)
        return TimerStepResult(next, events)
    }

    fun advance(state: TimerEngineState, deltaMicros: Long): TimerStepResult {
        if (!state.isRunning || deltaMicros <= 0L) {
            return TimerStepResult(state, emptyList())
        }
        if (state.phase == TimerPhase.IDLE || state.phase == TimerPhase.COMPLETED) {
            return TimerStepResult(state, emptyList())
        }

        val events = mutableListOf<TimerEvent>()
        var current = state
        var remainingDelta = deltaMicros

        while (remainingDelta > 0L && current.isRunning && current.phase != TimerPhase.COMPLETED) {
            val step = minOf(remainingDelta, current.remainingMicros.coerceAtLeast(1L))
            val prevSec = current.remainingSecondsCeil
            val newRemaining = (current.remainingMicros - step).coerceAtLeast(0L)

            if (current.phase == TimerPhase.PREP) {
                val nextSec = ceil(newRemaining.toDouble() / MICROS_PER_SECOND).toInt()
                if (nextSec in 1..3 && nextSec < prevSec) {
                    events.add(TimerEvent.PrepTick(nextSec))
                }
            }

            if (TimerEngineState.isWorkPhase(current.phase)) {
                current = current.copy(elapsedWorkMicros = current.elapsedWorkMicros + step)
                current = emitWorkSubEvents(current, step, newRemaining, events)
            }

            current = current.copy(remainingMicros = newRemaining)
            remainingDelta -= step

            if (current.remainingMicros <= 0L) {
                current = transitionNextPhase(current, events)
            }
        }

        return TimerStepResult(current, events)
    }

    fun effectiveTempoBpmForRound(
        baseBpm: Int,
        roundIndex: Int,
        totalRounds: Int,
        isPyramid: Boolean,
    ): Int {
        if (baseBpm <= 0) return 0
        if (!isPyramid || totalRounds <= 1) return baseBpm.coerceIn(10, 120)
        val mid = (totalRounds + 1) / 2.0
        val dist = kotlin.math.abs(roundIndex - mid)
        val maxDist = (totalRounds - 1) / 2.0
        val norm = if (maxDist <= 0.0) 1.0 else 1.0 - (dist / maxDist)
        val delta = (norm * 14.0).roundToInt()
        return (baseBpm + delta).coerceIn(12, 120)
    }

    private fun emitWorkSubEvents(
        state: TimerEngineState,
        stepMicros: Long,
        newRemainingMicros: Long,
        events: MutableList<TimerEvent>,
    ): TimerEngineState {
        var updated = state
        val warnMicros = updated.preset.warningSeconds * MICROS_PER_SECOND
        if (updated.phase == TimerPhase.ROUND &&
            warnMicros > 0L &&
            !updated.warningFiredForRound &&
            newRemainingMicros in 1L..warnMicros
        ) {
            updated = updated.copy(
                phase = TimerPhase.WARNING_10S,
                warningFiredForRound = true,
            )
            events.add(TimerEvent.ClapperWarning(updated.currentRound))
        }

        val bpm = updated.effectiveTempoBpm
        if (bpm > 0 && newRemainingMicros > 0L) {
            val periodMicros = (MICROS_PER_MINUTE / bpm).coerceAtLeast(100_000L)
            var tElapsed = updated.tempoElapsedMicros + stepMicros
            var beatIdx = updated.tempoBeatIndex
            while (tElapsed >= periodMicros) {
                tElapsed -= periodMicros
                beatIdx += 1
                events.add(TimerEvent.TempoBellTick(beatIdx, bpm))
            }
            updated = updated.copy(tempoElapsedMicros = tElapsed, tempoBeatIndex = beatIdx)
        }

        val calloutMicros = (updated.calloutIntervalMs * MICROS_PER_MILLI).coerceAtLeast(1_500_000L)
        if (newRemainingMicros > 0L) {
            var cElapsed = updated.comboElapsedMicros + stepMicros
            var cueIdx = updated.comboCueIndex
            while (cElapsed >= calloutMicros) {
                cElapsed -= calloutMicros
                cueIdx += 1
                events.add(TimerEvent.ComboCalloutCue(cueIdx))
            }
            updated = updated.copy(comboElapsedMicros = cElapsed, comboCueIndex = cueIdx)
        }

        return updated
    }

    private fun transitionNextPhase(
        state: TimerEngineState,
        events: MutableList<TimerEvent>,
    ): TimerEngineState {
        val preset = state.preset
        return when (state.phase) {
            TimerPhase.PREP -> {
                val roundMicros = preset.roundSeconds * MICROS_PER_SECOND
                val nextPhase = initialWorkPhase(roundMicros, preset.warningSeconds)
                events.add(TimerEvent.StartRoundBell(state.currentRound))
                if (nextPhase == TimerPhase.WARNING_10S) {
                    events.add(TimerEvent.ClapperWarning(state.currentRound))
                }
                state.copy(
                    phase = nextPhase,
                    remainingMicros = roundMicros,
                    phaseTotalMicros = roundMicros,
                    tempoElapsedMicros = 0L,
                    comboElapsedMicros = 0L,
                    warningFiredForRound = nextPhase == TimerPhase.WARNING_10S,
                )
            }

            TimerPhase.ROUND, TimerPhase.WARNING_10S -> {
                if (state.currentRound >= preset.rounds) {
                    events.add(TimerEvent.RestBell(state.currentRound))
                    events.add(TimerEvent.WorkoutCompleted)
                    state.copy(
                        phase = TimerPhase.COMPLETED,
                        remainingMicros = 0L,
                        isRunning = false,
                    )
                } else if (preset.restSeconds > 0) {
                    val restMicros = preset.restSeconds * MICROS_PER_SECOND
                    events.add(TimerEvent.RestBell(state.currentRound))
                    state.copy(
                        phase = TimerPhase.REST,
                        remainingMicros = restMicros,
                        phaseTotalMicros = restMicros,
                        tempoElapsedMicros = 0L,
                        comboElapsedMicros = 0L,
                        warningFiredForRound = false,
                    )
                } else {
                    val nextRound = state.currentRound + 1
                    val roundMicros = preset.roundSeconds * MICROS_PER_SECOND
                    val nextPhase = initialWorkPhase(roundMicros, preset.warningSeconds)
                    events.add(TimerEvent.StartRoundBell(nextRound))
                    state.copy(
                        phase = nextPhase,
                        currentRound = nextRound,
                        remainingMicros = roundMicros,
                        phaseTotalMicros = roundMicros,
                        tempoElapsedMicros = 0L,
                        comboElapsedMicros = 0L,
                        warningFiredForRound = nextPhase == TimerPhase.WARNING_10S,
                    )
                }
            }

            TimerPhase.REST -> {
                val nextRound = state.currentRound + 1
                val roundMicros = preset.roundSeconds * MICROS_PER_SECOND
                val nextPhase = initialWorkPhase(roundMicros, preset.warningSeconds)
                events.add(TimerEvent.StartRoundBell(nextRound))
                if (nextPhase == TimerPhase.WARNING_10S) {
                    events.add(TimerEvent.ClapperWarning(nextRound))
                }
                state.copy(
                    phase = nextPhase,
                    currentRound = nextRound,
                    remainingMicros = roundMicros,
                    phaseTotalMicros = roundMicros,
                    tempoElapsedMicros = 0L,
                    comboElapsedMicros = 0L,
                    warningFiredForRound = nextPhase == TimerPhase.WARNING_10S,
                )
            }

            TimerPhase.IDLE, TimerPhase.COMPLETED -> state
        }
    }

    private fun initialWorkPhase(roundMicros: Long, warningSeconds: Int): TimerPhase {
        val warnMicros = warningSeconds * MICROS_PER_SECOND
        return if (warnMicros > 0L && roundMicros <= warnMicros) {
            TimerPhase.WARNING_10S
        } else {
            TimerPhase.ROUND
        }
    }
}
