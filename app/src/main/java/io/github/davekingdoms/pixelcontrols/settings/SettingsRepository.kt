package io.github.davekingdoms.pixelcontrols.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import io.github.davekingdoms.pixelcontrols.log.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Reads and writes [Settings]. One instance per process, like the DataStore it wraps. */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
) {
    /** Loaded eagerly, so that the first key press already finds the saved values. */
    val settings: StateFlow<Settings> = dataStore.data
        .catch { error ->
            if (error !is IOException) throw error
            Logger.e("Settings not readable, using the defaults", error)
            emit(emptyPreferences())
        }
        .map(::toSettings)
        .stateIn(scope, SharingStarted.Eagerly, Settings())

    suspend fun setAutoDismissMs(value: Int) {
        dataStore.edit { it[AUTO_DISMISS_MS] = value }
    }

    suspend fun setPopupVerticalBias(value: Float) {
        dataStore.edit { it[POPUP_VERTICAL_BIAS] = value.coerceIn(0f, 1f) }
    }

    private fun toSettings(preferences: Preferences): Settings {
        val defaults = Settings()
        return Settings(
            autoDismissMs = preferences[AUTO_DISMISS_MS] ?: defaults.autoDismissMs,
            popupVerticalBias = preferences[POPUP_VERTICAL_BIAS] ?: defaults.popupVerticalBias,
        )
    }

    private companion object {
        val AUTO_DISMISS_MS = intPreferencesKey("auto_dismiss_ms")
        val POPUP_VERTICAL_BIAS = floatPreferencesKey("popup_vertical_bias")
    }
}
