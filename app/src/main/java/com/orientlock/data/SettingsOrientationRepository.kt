package com.orientlock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.orientlock.domain.AppSettings
import com.orientlock.domain.DisplayRotation
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.OrientationMode
import com.orientlock.domain.OrientationRepository
import com.orientlock.domain.shouldReapply
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsOrientationRepository(
    private val dataStore: DataStore<Preferences>,
    private val writer: SystemOrientationWriter,
) : OrientationRepository {

    private object Keys {
        val MODE = stringPreferencesKey("mode")
        val PINNED_ROTATION = intPreferencesKey("pinned_rotation")
        val AUTO_START = booleanPreferencesKey("auto_start_on_boot")
        val NOTIFICATION = booleanPreferencesKey("persistent_notification")
        val GUARD = booleanPreferencesKey("guard_enabled")
        val NATURAL = stringPreferencesKey("natural_orientation")
    }

    override val settings: Flow<AppSettings> = dataStore.data.map { it.toAppSettings() }

    override suspend fun snapshot(): AppSettings =
        dataStore.data.first().toAppSettings()

    override suspend fun setMode(mode: OrientationMode) {
        val pinned = if (mode == OrientationMode.CURRENT) writer.displayRotation() else 0
        dataStore.edit { prefs ->
            prefs[Keys.MODE] = mode.storageName
            prefs[Keys.PINNED_ROTATION] = pinned
        }
        val natural = if (mode == OrientationMode.AUTO) {
            null
        } else {
            resolveNaturalOrientation(snapshot().naturalOrientation)
        }
        writer.apply(mode, natural, pinned)
    }

    override suspend fun guardTick(): Boolean {
        val snap = snapshot()
        if (!snap.guardEnabled) return false
        if (snap.mode == OrientationMode.AUTO) return false
        val natural = resolveNaturalOrientation(snap.naturalOrientation)
        val current = writer.readState()
        if (!shouldReapply(current, snap.mode, natural)) return false
        writer.apply(snap.mode, natural, snap.pinnedRotation)
        return true
    }

    override suspend fun setAutoStartOnBoot(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_START] = enabled }
    }

    override suspend fun setPersistentNotification(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATION] = enabled }
    }

    override suspend fun setGuardEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.GUARD] = enabled }
    }

    private suspend fun resolveNaturalOrientation(cached: NaturalOrientation?): NaturalOrientation {
        cached?.let { return it }
        val reading = writer.naturalOrientation()
        if (reading.stable) {
            dataStore.edit { it[Keys.NATURAL] = reading.orientation.name }
        }
        return reading.orientation
    }

    private fun Preferences.toAppSettings(): AppSettings {
        val mode = OrientationMode.fromStorageName(this[Keys.MODE])
        return AppSettings(
            mode = mode,
            pinnedRotation = (this[Keys.PINNED_ROTATION] ?: 0).takeIf {
                it in DisplayRotation.NATURAL..DisplayRotation.THREE_QUARTER
            } ?: 0,
            autoStartOnBoot = this[Keys.AUTO_START] ?: true,
            persistentNotification = this[Keys.NOTIFICATION] ?: true,
            guardEnabled = this[Keys.GUARD] ?: true,
            naturalOrientation = this[Keys.NATURAL]
                ?.let { name -> NaturalOrientation.entries.firstOrNull { it.name == name } },
        )
    }
}
