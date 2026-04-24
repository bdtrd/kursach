package com.meowmurmur.kursach.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val temperatureUnitKey = stringPreferencesKey("temperature_unit")

class UserPreferencesStore(private val context: Context) {

    val temperatureUnit: Flow<TemperatureUnit> = context.appDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            TemperatureUnit.fromStoredValue(preferences[temperatureUnitKey])
        }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.appDataStore.edit { preferences ->
            preferences[temperatureUnitKey] = unit.storedValue
        }
    }
}
