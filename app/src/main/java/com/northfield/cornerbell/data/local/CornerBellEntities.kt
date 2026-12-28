package com.northfield.cornerbell.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.cornerbell.domain.model.CampSession
import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.Discipline
import com.northfield.cornerbell.domain.model.RoundPreset
import com.northfield.cornerbell.domain.model.SessionSource
import com.northfield.cornerbell.domain.model.Stance
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Entity(tableName = "round_presets")
data class RoundPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val discipline: String,
    val rounds: Int,
    val roundSeconds: Int,
    val restSeconds: Int,
    val prepSeconds: Int,
    val warningSeconds: Int,
    val tempoBpm: Int,
    val isPyramid: Boolean,
    val isBuiltIn: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "combo_decks")
data class ComboDeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val stance: String,
    val discipline: String,
    val calloutIntervalMs: Long,
    val weightsJson: String,
    val defenseProbability: Float,
    val minComboLength: Int,
    val maxComboLength: Int,
    val isBuiltIn: Boolean,
    val isProOnly: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "camp_sessions")
data class CampSessionEntity(
    @PrimaryKey val id: String,
    val timestampEpochMs: Long,
    val presetName: String,
    val discipline: String,
    val roundsCompleted: Int,
    val totalWorkSeconds: Int,
    val tempoBpm: Int,
    val rpe: Int,
    val combosCalled: Int,
    val notes: String,
    val source: String,
)

private val weightsSerializer = MapSerializer(String.serializer(), Int.serializer())
private val entityJson = Json { ignoreUnknownKeys = true }

fun RoundPresetEntity.toDomain(): RoundPreset = RoundPreset(
    id = id,
    name = name,
    discipline = runCatching { Discipline.valueOf(discipline) }.getOrDefault(Discipline.BOXING),
    rounds = rounds,
    roundSeconds = roundSeconds,
    restSeconds = restSeconds,
    prepSeconds = prepSeconds,
    warningSeconds = warningSeconds,
    tempoBpm = tempoBpm,
    isPyramid = isPyramid,
    isBuiltIn = isBuiltIn,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun RoundPreset.toEntity(): RoundPresetEntity = RoundPresetEntity(
    id = id,
    name = name,
    discipline = discipline.name,
    rounds = rounds,
    roundSeconds = roundSeconds,
    restSeconds = restSeconds,
    prepSeconds = prepSeconds,
    warningSeconds = warningSeconds,
    tempoBpm = tempoBpm,
    isPyramid = isPyramid,
    isBuiltIn = isBuiltIn,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun ComboDeckEntity.toDomain(): ComboDeck {
    val parsedWeights = runCatching {
        entityJson.decodeFromString(weightsSerializer, weightsJson)
    }.getOrDefault(emptyMap())
    return ComboDeck(
        id = id,
        name = name,
        stance = runCatching { Stance.valueOf(stance) }.getOrDefault(Stance.ORTHODOX),
        discipline = runCatching { Discipline.valueOf(discipline) }.getOrDefault(Discipline.BOXING),
        calloutIntervalMs = calloutIntervalMs,
        strikeWeights = parsedWeights,
        defenseProbability = defenseProbability,
        minComboLength = minComboLength,
        maxComboLength = maxComboLength,
        isBuiltIn = isBuiltIn,
        isProOnly = isProOnly,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun ComboDeck.toEntity(): ComboDeckEntity = ComboDeckEntity(
    id = id,
    name = name,
    stance = stance.name,
    discipline = discipline.name,
    calloutIntervalMs = calloutIntervalMs,
    weightsJson = entityJson.encodeToString(weightsSerializer, strikeWeights),
    defenseProbability = defenseProbability,
    minComboLength = minComboLength,
    maxComboLength = maxComboLength,
    isBuiltIn = isBuiltIn,
    isProOnly = isProOnly,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun CampSessionEntity.toDomain(): CampSession = CampSession(
    id = id,
    timestampEpochMs = timestampEpochMs,
    presetName = presetName,
    discipline = runCatching { Discipline.valueOf(discipline) }.getOrDefault(Discipline.BOXING),
    roundsCompleted = roundsCompleted,
    totalWorkSeconds = totalWorkSeconds,
    tempoBpm = tempoBpm,
    rpe = rpe,
    combosCalled = combosCalled,
    notes = notes,
    source = runCatching { SessionSource.valueOf(source) }.getOrDefault(SessionSource.TIMER),
)

fun CampSession.toEntity(): CampSessionEntity = CampSessionEntity(
    id = id,
    timestampEpochMs = timestampEpochMs,
    presetName = presetName,
    discipline = discipline.name,
    roundsCompleted = roundsCompleted,
    totalWorkSeconds = totalWorkSeconds,
    tempoBpm = tempoBpm,
    rpe = rpe,
    combosCalled = combosCalled,
    notes = notes,
    source = source.name,
)
