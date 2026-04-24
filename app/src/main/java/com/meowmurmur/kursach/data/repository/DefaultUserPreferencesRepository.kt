package com.meowmurmur.kursach.data.repository

import com.meowmurmur.kursach.data.local.UserPreferencesStore
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import com.meowmurmur.kursach.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class DefaultUserPreferencesRepository(
    private val userPreferencesStore: UserPreferencesStore
) : UserPreferencesRepository {

    override val temperatureUnit: Flow<TemperatureUnit> = userPreferencesStore.temperatureUnit

    override suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        userPreferencesStore.setTemperatureUnit(unit)
    }
}
