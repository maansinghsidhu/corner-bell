package com.northfield.cornerbell.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.cornerbell.domain.engine.DefaultCombatCatalog

@Database(
    entities = [
        RoundPresetEntity::class,
        ComboDeckEntity::class,
        CampSessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CornerBellDatabase : RoomDatabase() {
    abstract fun dao(): CornerBellDao

    suspend fun ensureSeeded() {
        val dao = dao()
        if (dao.countPresets() == 0) {
            dao.upsertPresets(DefaultCombatCatalog.defaultPresets.map { it.toEntity() })
        }
        if (dao.countDecks() == 0) {
            dao.upsertDecks(DefaultCombatCatalog.defaultDecks.map { it.toEntity() })
        }
    }

    companion object {
        @Volatile
        private var instance: CornerBellDatabase? = null

        fun getInstance(context: Context): CornerBellDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CornerBellDatabase::class.java,
                    "corner_bell.db",
                ).build().also { instance = it }
            }
    }
}
