package com.northfield.cornerbell.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Discipline {
    BOXING,
    MUAY_THAI,
    MMA,
    HEAVY_BAG,
    SHADOWBOXING,
}

@Serializable
enum class TimerPhase {
    IDLE,
    PREP,
    ROUND,
    WARNING_10S,
    REST,
    COMPLETED,
}

@Serializable
enum class Stance {
    ORTHODOX,
    SOUTHPAW,
    SWITCH,
}

@Serializable
enum class StrikeCategory {
    PUNCH,
    KICK,
    ELBOW_KNEE,
    DEFENSE,
    GRAPPLING,
}

@Serializable
data class StrikeToken(
    val id: String,
    val code: String,
    val spokenLabel: String,
    val teleprompterLabel: String,
    val category: StrikeCategory,
)

@Serializable
data class RoundPreset(
    val id: String,
    val name: String,
    val discipline: Discipline,
    val rounds: Int,
    val roundSeconds: Int,
    val restSeconds: Int,
    val prepSeconds: Int = 10,
    val warningSeconds: Int = 10,
    val tempoBpm: Int = 0,
    val isPyramid: Boolean = false,
    val isBuiltIn: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
) {
    val totalWorkoutSeconds: Int
        get() = prepSeconds + (rounds * roundSeconds) + ((rounds - 1).coerceAtLeast(0) * restSeconds)
}

@Serializable
data class ComboDeck(
    val id: String,
    val name: String,
    val stance: Stance,
    val discipline: Discipline,
    val calloutIntervalMs: Long = 3500L,
    val strikeWeights: Map<String, Int>,
    val defenseProbability: Float = 0.28f,
    val minComboLength: Int = 2,
    val maxComboLength: Int = 4,
    val isBuiltIn: Boolean = false,
    val isProOnly: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
enum class SessionSource {
    TIMER,
    MANUAL,
    AI_COACH,
}

@Serializable
data class CampSession(
    val id: String,
    val timestampEpochMs: Long,
    val presetName: String,
    val discipline: Discipline,
    val roundsCompleted: Int,
    val totalWorkSeconds: Int,
    val tempoBpm: Int,
    val rpe: Int,
    val combosCalled: Int,
    val notes: String = "",
    val source: SessionSource = SessionSource.TIMER,
)

@Serializable
data class AiCoachPlan(
    val title: String,
    val stanceFocus: Stance,
    val coachSummary: String,
    val preset: RoundPreset,
    val comboDeck: ComboDeck,
    val drillCues: List<String>,
    val isLiveAi: Boolean = false,
)

@Serializable
data class CampExportBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val presets: List<RoundPreset> = emptyList(),
    val decks: List<ComboDeck> = emptyList(),
    val sessions: List<CampSession> = emptyList(),
)
