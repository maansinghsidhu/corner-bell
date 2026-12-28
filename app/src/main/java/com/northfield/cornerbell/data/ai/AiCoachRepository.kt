package com.northfield.cornerbell.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.cornerbell.domain.model.AiCoachPlan
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.Stance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
private data class AiCoachJsonResponse(
    val title: String,
    val coachSummary: String,
    val rounds: Int = 5,
    val roundSeconds: Int = 180,
    val restSeconds: Int = 60,
    val tempoBpm: Int = 32,
    val isPyramid: Boolean = true,
    val calloutIntervalMs: Long = 3000L,
    val defenseProbability: Float = 0.30f,
    val strikeWeights: Map<String, Int> = emptyMap(),
    val drillCues: List<String> = emptyList(),
)

class AiCoachRepository(context: Context) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateCampPlan(
        promptNotes: String,
        discipline: Discipline,
        stance: Stance,
        drillBitmap: Bitmap? = null,
    ): AiCoachPlan = withContext(Dispatchers.IO) {
        val trimmedNotes = promptNotes.trim().ifBlank { "Sharp counter-striking and footwork pace" }
        val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

        if (hasFirebase) {
            val livePlan = runCatching {
                requestLiveGeminiPlan(trimmedNotes, discipline, stance, drillBitmap)
            }.getOrNull()
            if (livePlan != null) {
                return@withContext livePlan
            }
        }

        buildDeterministicFallbackPlan(trimmedNotes, discipline, stance)
    }

    private suspend fun requestLiveGeminiPlan(
        notes: String,
        discipline: Discipline,
        stance: Stance,
        bitmap: Bitmap?,
    ): AiCoachPlan? {
        val model = Firebase.ai.generativeModel("gemini-2.5-flash")
        val schemaPrompt = buildString {
            appendLine("You are an elite Boxing, Muay Thai, and MMA corner coach.")
            appendLine("Respond with ONLY valid JSON matching this schema (no markdown fences):")
            appendLine("{")
            appendLine("  \"title\": \"short drill title\",")
            appendLine("  \"coachSummary\": \"2-sentence tactical summary\",")
            appendLine("  \"rounds\": 5,")
            appendLine("  \"roundSeconds\": 180,")
            appendLine("  \"restSeconds\": 60,")
            appendLine("  \"tempoBpm\": 32,")
            appendLine("  \"isPyramid\": true,")
            appendLine("  \"calloutIntervalMs\": 3000,")
            appendLine("  \"defenseProbability\": 0.32,")
            appendLine("  \"strikeWeights\": {\"jab\": 9, \"cross\": 8, \"lead_hook\": 6, \"slip\": 6},")
            appendLine("  \"drillCues\": [\"cue 1\", \"cue 2\", \"cue 3\"]")
            appendLine("}")
            appendLine(
                "Allowed strikeWeights keys: jab, cross, lead_hook, rear_hook, lead_upper, " +
                    "rear_upper, body_hook, teep, low_kick, switch_kick, knee, elbow, slip, roll, check, pivot, sprawl.",
            )
            appendLine("Discipline: ${discipline.name}, Stance: ${stance.name}, Fighter Notes: $notes")
        }

        val response = if (bitmap != null) {
            model.generateContent(
                content {
                    image(bitmap)
                    text(schemaPrompt)
                },
            )
        } else {
            model.generateContent(schemaPrompt)
        }

        val rawText = response.text?.trim().orEmpty()
        val jsonPayload = extractJsonObject(rawText) ?: return null
        val parsed = runCatching { json.decodeFromString(AiCoachJsonResponse.serializer(), jsonPayload) }
            .getOrNull() ?: return null

        val now = System.currentTimeMillis()
        val preset = RoundPreset(
            id = "ai_preset_${UUID.randomUUID().toString().take(8)}",
            name = parsed.title.take(36),
            discipline = discipline,
            rounds = parsed.rounds.coerceIn(1, 12),
            roundSeconds = parsed.roundSeconds.coerceIn(30, 300),
            restSeconds = parsed.restSeconds.coerceIn(15, 120),
            prepSeconds = 10,
            warningSeconds = 10,
            tempoBpm = parsed.tempoBpm.coerceIn(0, 60),
            isPyramid = parsed.isPyramid,
            isBuiltIn = false,
            updatedAtEpochMs = now,
        )
        val deck = ComboDeck(
            id = "ai_deck_${UUID.randomUUID().toString().take(8)}",
            name = "${parsed.title.take(26)} Deck",
            stance = stance,
            discipline = discipline,
            calloutIntervalMs = parsed.calloutIntervalMs.coerceIn(1800L, 8000L),
            strikeWeights = parsed.strikeWeights.ifEmpty { defaultWeightsFor(discipline, stance) },
            defenseProbability = parsed.defenseProbability.coerceIn(0.1f, 0.7f),
            minComboLength = 2,
            maxComboLength = 4,
            isBuiltIn = false,
            isProOnly = false,
            updatedAtEpochMs = now,
        )

        return AiCoachPlan(
            title = parsed.title.take(40),
            stanceFocus = stance,
            coachSummary = parsed.coachSummary,
            preset = preset,
            comboDeck = deck,
            drillCues = parsed.drillCues.take(4).ifEmpty {
                listOf("Snap the lead hand back to cheekbone", "Exit on an angle after every 3-strike burst")
            },
            isLiveAi = true,
        )
    }

    fun buildDeterministicFallbackPlan(
        notes: String,
        discipline: Discipline,
        stance: Stance,
    ): AiCoachPlan {
        val now = System.currentTimeMillis()
        val lower = notes.lowercase()
        val isPressure = "pressure" in lower || "bag" in lower || "conditioning" in lower
        val title = resolveFallbackTitle(lower, discipline, stance, isPressure)
        val rounds = if (isPressure) 6 else 5
        val roundSeconds = if (discipline == Discipline.MMA) 300 else 180
        val tempoBpm = if (isPressure) 36 else 28

        val preset = RoundPreset(
            id = "ai_preset_${UUID.randomUUID().toString().take(8)}",
            name = title.take(36),
            discipline = discipline,
            rounds = rounds,
            roundSeconds = roundSeconds,
            restSeconds = 60,
            prepSeconds = 10,
            warningSeconds = 10,
            tempoBpm = tempoBpm,
            isPyramid = true,
            isBuiltIn = false,
            updatedAtEpochMs = now,
        )
        val deck = ComboDeck(
            id = "ai_deck_${UUID.randomUUID().toString().take(8)}",
            name = "${title.take(24)} Deck",
            stance = stance,
            discipline = discipline,
            calloutIntervalMs = if (isPressure) 2700L else 3200L,
            strikeWeights = defaultWeightsFor(discipline, stance),
            defenseProbability = if (stance == Stance.SOUTHPAW) 0.36f else 0.30f,
            minComboLength = 2,
            maxComboLength = 4,
            isBuiltIn = false,
            isProOnly = false,
            updatedAtEpochMs = now,
        )
        val stanceCue = if (stance == Stance.SOUTHPAW) {
            "Keep lead foot outside orthodox toe line and counter with 2-3B"
        } else {
            "Double the jab to draw the guard before ripping low kick or body hook"
        }
        val cues = listOf(
            "Focus: $notes",
            "Anchor tempo bell at $tempoBpm BPM pyramid across $rounds rounds",
            stanceCue,
        )
        val discLabel = discipline.name.lowercase().replace('_', ' ')
        return AiCoachPlan(
            title = title,
            stanceFocus = stance,
            coachSummary = "Tailored $discLabel progression built for $stance stance with pyramid tempo peaks.",
            preset = preset,
            comboDeck = deck,
            drillCues = cues,
            isLiveAi = false,
        )
    }

    private fun resolveFallbackTitle(
        lowerNotes: String,
        discipline: Discipline,
        stance: Stance,
        isPressure: Boolean,
    ): String {
        val stanceLabel = stance.name.lowercase().replaceFirstChar { it.uppercase() }
        val isClinch = "clinch" in lowerNotes ||
            "knee" in lowerNotes ||
            "elbow" in lowerNotes ||
            discipline == Discipline.MUAY_THAI
        val isGrapple = "sprawl" in lowerNotes || "takedown" in lowerNotes || discipline == Discipline.MMA
        return when {
            isClinch -> "$stanceLabel Clinch & 8-Limbs"
            isGrapple -> "Anti-Wrestling Counter & Sprawl"
            isPressure -> "High-Pace Pyramid Pressure Camp"
            else -> "$stanceLabel Counter-Angle Camp"
        }
    }

    private fun defaultWeightsFor(discipline: Discipline, stance: Stance): Map<String, Int> = when (discipline) {
        Discipline.MUAY_THAI -> mapOf(
            "jab" to 7,
            "cross" to 7,
            "teep" to 8,
            "low_kick" to 8,
            "switch_kick" to 7,
            "knee" to 6,
            "elbow" to 6,
            "check" to 8,
        )
        Discipline.MMA -> mapOf(
            "jab" to 8,
            "cross" to 8,
            "lead_hook" to 6,
            "low_kick" to 7,
            "knee" to 5,
            "sprawl" to 9,
            "pivot" to 6,
        )
        else -> mapOf(
            "jab" to 9,
            "cross" to if (stance == Stance.SOUTHPAW) 9 else 8,
            "lead_hook" to 7,
            "body_hook" to 6,
            "lead_upper" to 5,
            "slip" to 7,
            "roll" to 5,
            "pivot" to 6,
        )
    }

    private fun extractJsonObject(raw: String): String? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return raw.substring(start, end + 1)
    }
}
