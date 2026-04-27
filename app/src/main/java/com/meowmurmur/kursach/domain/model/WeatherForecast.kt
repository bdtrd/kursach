package com.meowmurmur.kursach.domain.model

import java.time.LocalDateTime

data class WeatherForecast(
    val city: SavedCity,
    val currentTemperature: Double,
    val weatherCode: Int,
    val updatedAt: LocalDateTime,
    val dailyForecasts: List<DailyForecast>
)
