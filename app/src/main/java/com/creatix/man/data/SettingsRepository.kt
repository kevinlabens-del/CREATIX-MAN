package com.creatix.man.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "user_settings")

data class UserSettings(
    val overlayEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val OverlayEnabled = booleanPreferencesKey("overlay_enabled")
        val SoundEnabled = booleanPreferencesKey("sound_enabled")
        val ReduceMotion = booleanPreferencesKey("reduce_motion")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }
        .map { preferences ->
            UserSettings(
                overlayEnabled = preferences[Keys.OverlayEnabled] ?: true,
                soundEnabled = preferences[Keys.SoundEnabled] ?: true,
                reduceMotion = preferences[Keys.ReduceMotion] ?: false,
            )
        }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.OverlayEnabled] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SoundEnabled] = enabled }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ReduceMotion] = enabled }
    }
}
