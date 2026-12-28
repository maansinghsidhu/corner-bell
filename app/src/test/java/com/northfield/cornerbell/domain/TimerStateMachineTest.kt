package com.northfield.cornerbell.domain

import com.northfield.cornerbell.domain.engine.TimerEngineState
import com.northfield.cornerbell.domain.engine.TimerEvent
import com.northfield.cornerbell.domain.engine.TimerStateMachine
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.TimerPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerStateMachineTest {
    private val testPreset = RoundPreset(
        id = "test_preset",
        name = "Test 2x30s",
        discipline = Discipline.BOXING,
        rounds = 2,
        roundSeconds = 30,
        restSeconds = 10,
        prepSeconds = 5,
        warningSeconds = 10,
        tempoBpm = 60,
        isPyramid = false,
    )

    @Test
    fun `full workout transitions through prep, round, 10s clapper, rest, and completed`() {
        val initial = TimerStateMachine.loadPreset(testPreset, calloutIntervalMs = 5000L)
        assertEquals(TimerPhase.IDLE, initial.phase)

        val started = TimerStateMachine.start(initial)
        assertEquals(TimerPhase.PREP, started.state.phase)
        assertTrue(started.state.isRunning)

        // Advance 5s through prep -> enters Round 1 + StartRoundBell
        val afterPrep = TimerStateMachine.advance(started.state, 5L * TimerEngineState.MICROS_PER_SECOND)
        assertEquals(TimerPhase.ROUND, afterPrep.state.phase)
        assertEquals(1, afterPrep.state.currentRound)
        assertTrue(afterPrep.events.any { it is TimerEvent.StartRoundBell })

        // Advance 21s -> remaining 9s -> triggers WARNING_10S and ClapperWarning + TempoBellTicks
        val afterWarning = TimerStateMachine.advance(afterPrep.state, 21L * TimerEngineState.MICROS_PER_SECOND)
        assertEquals(TimerPhase.WARNING_10S, afterWarning.state.phase)
        assertTrue(afterWarning.events.any { it is TimerEvent.ClapperWarning })
        assertTrue(afterWarning.events.any { it is TimerEvent.TempoBellTick })
        assertTrue(afterWarning.events.any { it is TimerEvent.ComboCalloutCue })

        // Advance remaining 9s -> enters REST
        val afterRound1 = TimerStateMachine.advance(afterWarning.state, 9L * TimerEngineState.MICROS_PER_SECOND)
        assertEquals(TimerPhase.REST, afterRound1.state.phase)
        assertTrue(afterRound1.events.any { it is TimerEvent.RestBell })

        // Advance 10s rest + 30s round 2 -> COMPLETED
        val afterRest = TimerStateMachine.advance(afterRound1.state, 10L * TimerEngineState.MICROS_PER_SECOND)
        assertEquals(TimerPhase.ROUND, afterRest.state.phase)
        assertEquals(2, afterRest.state.currentRound)

        val finished = TimerStateMachine.advance(afterRest.state, 30L * TimerEngineState.MICROS_PER_SECOND)
        assertEquals(TimerPhase.COMPLETED, finished.state.phase)
        assertFalse(finished.state.isRunning)
        assertTrue(finished.events.any { it is TimerEvent.WorkoutCompleted })
    }

    @Test
    fun `pyramid tempo peaks in middle rounds and tapers on ends`() {
        val r1 = TimerStateMachine.effectiveTempoBpmForRound(baseBpm = 28, roundIndex = 1, totalRounds = 5, isPyramid = true)
        val r3 = TimerStateMachine.effectiveTempoBpmForRound(baseBpm = 28, roundIndex = 3, totalRounds = 5, isPyramid = true)
        val r5 = TimerStateMachine.effectiveTempoBpmForRound(baseBpm = 28, roundIndex = 5, totalRounds = 5, isPyramid = true)

        assertEquals(28, r1)
        assertTrue(r3 > r1)
        assertEquals(r1, r5)
    }

    @Test
    fun `pause resume and reset preserve deterministic state`() {
        val started = TimerStateMachine.start(TimerStateMachine.loadPreset(testPreset)).state
        val paused = TimerStateMachine.pause(started)
        assertFalse(paused.isRunning)

        val noopStep = TimerStateMachine.advance(paused, 2_000_000L)
        assertEquals(paused.remainingMicros, noopStep.state.remainingMicros)

        val resumed = TimerStateMachine.resume(paused)
        assertTrue(resumed.isRunning)

        val reset = TimerStateMachine.reset(resumed)
        assertEquals(TimerPhase.IDLE, reset.phase)
        assertEquals(30, reset.remainingSecondsCeil)
    }
}
