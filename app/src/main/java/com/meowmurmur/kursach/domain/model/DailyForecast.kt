package com.meowmurmur.kursach.domain.model

import java.time.LocalDate

data class DailyForecast(
    val date: LocalDate,
    val maxTemperature: Double,
    val minTemperature: Double,
    val weatherCode: Int
)
