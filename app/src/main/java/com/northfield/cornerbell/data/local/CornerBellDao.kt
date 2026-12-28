package com.northfield.cornerbell.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CornerBellDao {
    @Query("SELECT * FROM round_presets ORDER BY isBuiltIn DESC, updatedAtEpochMs DESC")
    fun observePresets(): Flow<List<RoundPresetEntity>>

    @Query("SELECT * FROM round_presets ORDER BY isBuiltIn DESC, updatedAtEpochMs DESC")
    suspend fun getAllPresets(): List<RoundPresetEntity>

    @Query("SELECT COUNT(*) FROM round_presets")
    suspend fun countPresets(): Int

    @Upsert
    suspend fun upsertPreset(entity: RoundPresetEntity)

    @Upsert
    suspend fun upsertPresets(entities: List<RoundPresetEntity>)

    @Query("DELETE FROM round_presets WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomPreset(id: String)

    @Query("SELECT * FROM combo_decks ORDER BY isBuiltIn DESC, updatedAtEpochMs DESC")
    fun observeDecks(): Flow<List<ComboDeckEntity>>

    @Query("SELECT * FROM combo_decks ORDER BY isBuiltIn DESC, updatedAtEpochMs DESC")
    suspend fun getAllDecks(): List<ComboDeckEntity>

    @Query("SELECT COUNT(*) FROM combo_decks")
    suspend fun countDecks(): Int

    @Upsert
    suspend fun upsertDeck(entity: ComboDeckEntity)

    @Upsert
    suspend fun upsertDecks(entities: List<ComboDeckEntity>)

    @Query("DELETE FROM combo_decks WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomDeck(id: String)

    @Query("SELECT * FROM camp_sessions ORDER BY timestampEpochMs DESC")
    fun observeSessions(): Flow<List<CampSessionEntity>>

    @Query("SELECT * FROM camp_sessions ORDER BY timestampEpochMs DESC")
    suspend fun getAllSessions(): List<CampSessionEntity>

    @Upsert
    suspend fun upsertSession(entity: CampSessionEntity)

    @Upsert
    suspend fun upsertSessions(entities: List<CampSessionEntity>)

    @Query("DELETE FROM camp_sessions WHERE id = :id")
    suspend fun deleteSession(id: String)
}
