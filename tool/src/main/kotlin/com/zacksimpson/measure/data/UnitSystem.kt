package com.zacksimpson.measure.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class UnitSystem { IMPERIAL, METRIC }

// the saved choice, cached here so screens can read it the moment they're built
// instead of waiting on the datastore. loaded once when the app opens.
object UnitSystemSetting {
    @Volatile
    var current: UnitSystem = UnitSystem.IMPERIAL
}

private val UNIT_SYSTEM_KEY = stringPreferencesKey("unit_system")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val unitSystem: Flow<UnitSystem> = dataStore.data.map { prefs ->
        prefs[UNIT_SYSTEM_KEY]?.let { name -> UnitSystem.values().firstOrNull { it.name == name } }
            ?: UnitSystem.IMPERIAL
    }

    suspend fun load() {
        UnitSystemSetting.current = unitSystem.first()
    }

    suspend fun setUnitSystem(system: UnitSystem) {
        UnitSystemSetting.current = system
        dataStore.edit { prefs -> prefs[UNIT_SYSTEM_KEY] = system.name }
    }
}
