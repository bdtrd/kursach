package com.meowmurmur.kursach.ui.main

import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.WeatherForecast

data class ForecastCardUiModel(
    val city: SavedCity,
    val forecast: WeatherForecast? = null,
    val isLoading: Boolean = false,
    val hasError: Boolean = false
)
