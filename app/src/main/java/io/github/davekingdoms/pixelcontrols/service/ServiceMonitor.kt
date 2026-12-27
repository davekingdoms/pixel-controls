package io.github.davekingdoms.pixelcontrols.service

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.davekingdoms.pixelcontrols.log.Logger
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Tells the configuration app whether the service is connected, and keeps the
 * history that shows if HyperOS kills it (ENGINEERING.md §1.B.4).
 */
class ServiceMonitor(
    private val dataStore: DataStore<Preferences>,
    /** Must outlive the service, or the disconnection would not be saved. */
    private val scope: CoroutineScope,
) {
    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    fun onConnected() {
        _connected.value = true
        save {
            it[LAST_CONNECTED_AT] = System.currentTimeMillis()
            it[CONNECTION_COUNT] = (it[CONNECTION_COUNT] ?: 0) + 1
        }
    }

    fun onDisconnected() {
        _connected.value = false
        save { it[LAST_DISCONNECTED_AT] = System.currentTimeMillis() }
    }

    private fun save(change: (MutablePreferences) -> Unit) {
        scope.launch {
            try {
                dataStore.edit { change(it) }
            } catch (error: IOException) {
                Logger.e("Service history not saved", error)
            }
        }
    }

    private companion object {
        val LAST_CONNECTED_AT = longPreferencesKey("service_last_connected_at")
        val LAST_DISCONNECTED_AT = longPreferencesKey("service_last_disconnected_at")
        val CONNECTION_COUNT = intPreferencesKey("service_connection_count")
    }
}
