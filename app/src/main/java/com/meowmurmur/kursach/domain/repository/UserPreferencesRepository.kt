package com.meowmurmur.kursach.domain.repository

import com.meowmurmur.kursach.domain.model.TemperatureUnit
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val temperatureUnit: Flow<TemperatureUnit>

    suspend fun setTemperatureUnit(unit: TemperatureUnit)
}
