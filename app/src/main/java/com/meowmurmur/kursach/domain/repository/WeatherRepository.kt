package com.meowmurmur.kursach.domain.repository

import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.WeatherForecast
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    val savedCities: Flow<List<SavedCity>>
    val canSearchCities: Boolean

    suspend fun resolveCity(query: String): SavedCity?
    suspend fun saveCity(city: SavedCity)
    suspend fun removeCity(cityId: String)
    suspend fun fetchForecast(city: SavedCity): WeatherForecast
}
