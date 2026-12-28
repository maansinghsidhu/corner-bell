package com.northfield.cornerbell.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.cornerBellDataStore: DataStore<Preferences> by preferencesDataStore(name = "corner_bell_prefs")

enum class ThemeModePreference {
    DARK,
    LIGHT,
    SYSTEM,
}

data class CornerBellUserPrefs(
    val activePresetId: String = "preset_boxing_pro",
    val activeDeckId: String = "deck_orthodox_boxing",
    val voiceCalloutsEnabled: Boolean = true,
    val audioDuckingEnabled: Boolean = true,
    val tempoBellEnabled: Boolean = true,
    val gloveTapAnywhereEnabled: Boolean = true,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.DARK,
    val debugProPreview: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val lastCloudEmail: String = "",
)

class UserPreferencesDataStore(context: Context) {
    private val store = context.applicationContext.cornerBellDataStore

    val prefsFlow: Flow<CornerBellUserPrefs> = store.data.map { prefs ->
        CornerBellUserPrefs(
            activePresetId = prefs[KEY_ACTIVE_PRESET_ID] ?: "preset_boxing_pro",
            activeDeckId = prefs[KEY_ACTIVE_DECK_ID] ?: "deck_orthodox_boxing",
            voiceCalloutsEnabled = prefs[KEY_VOICE_CALLOUTS] ?: true,
            audioDuckingEnabled = prefs[KEY_AUDIO_DUCKING] ?: true,
            tempoBellEnabled = prefs[KEY_TEMPO_BELL] ?: true,
            gloveTapAnywhereEnabled = prefs[KEY_GLOVE_TAP] ?: true,
            useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
            themeMode = runCatching {
                ThemeModePreference.valueOf(prefs[KEY_THEME_MODE] ?: ThemeModePreference.DARK.name)
            }.getOrDefault(ThemeModePreference.DARK),
            debugProPreview = prefs[KEY_DEBUG_PRO] ?: false,
            lastSyncedEpochMs = prefs[KEY_LAST_SYNCED_MS] ?: 0L,
            lastCloudEmail = prefs[KEY_CLOUD_EMAIL] ?: "",
        )
    }

    suspend fun snapshot(): CornerBellUserPrefs = withContext(Dispatchers.IO) {
        prefsFlow.first()
    }

    suspend fun setActivePresetId(id: String) = update { it[KEY_ACTIVE_PRESET_ID] = id }

    suspend fun setActiveDeckId(id: String) = update { it[KEY_ACTIVE_DECK_ID] = id }

    suspend fun setVoiceCalloutsEnabled(enabled: Boolean) = update { it[KEY_VOICE_CALLOUTS] = enabled }

    suspend fun setAudioDuckingEnabled(enabled: Boolean) = update { it[KEY_AUDIO_DUCKING] = enabled }

    suspend fun setTempoBellEnabled(enabled: Boolean) = update { it[KEY_TEMPO_BELL] = enabled }

    suspend fun setGloveTapAnywhereEnabled(enabled: Boolean) = update { it[KEY_GLOVE_TAP] = enabled }

    suspend fun setUseDynamicColor(enabled: Boolean) = update { it[KEY_DYNAMIC_COLOR] = enabled }

    suspend fun setThemeMode(mode: ThemeModePreference) = update { it[KEY_THEME_MODE] = mode.name }

    suspend fun setDebugProPreview(enabled: Boolean) = update { it[KEY_DEBUG_PRO] = enabled }

    suspend fun recordCloudSync(epochMs: Long, email: String) = update {
        it[KEY_LAST_SYNCED_MS] = epochMs
        it[KEY_CLOUD_EMAIL] = email
    }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        withContext(Dispatchers.IO) {
            store.edit(block)
        }
    }

    companion object {
        private val KEY_ACTIVE_PRESET_ID = stringPreferencesKey("active_preset_id")
        private val KEY_ACTIVE_DECK_ID = stringPreferencesKey("active_deck_id")
        private val KEY_VOICE_CALLOUTS = booleanPreferencesKey("voice_callouts")
        private val KEY_AUDIO_DUCKING = booleanPreferencesKey("audio_ducking")
        private val KEY_TEMPO_BELL = booleanPreferencesKey("tempo_bell")
        private val KEY_GLOVE_TAP = booleanPreferencesKey("glove_tap")
        private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DEBUG_PRO = booleanPreferencesKey("debug_pro_preview")
        private val KEY_LAST_SYNCED_MS = longPreferencesKey("last_synced_epoch_ms")
        private val KEY_CLOUD_EMAIL = stringPreferencesKey("last_cloud_email")
    }
}
