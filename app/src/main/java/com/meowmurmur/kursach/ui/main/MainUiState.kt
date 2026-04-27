package com.meowmurmur.kursach.ui.main

import androidx.annotation.StringRes
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.domain.model.TemperatureUnit

data class MainUiState(
    val query: String = "",
    val cards: List<ForecastCardUiModel> = emptyList(),
    val isLoading: Boolean = false,
    @param:StringRes val emptyStateResId: Int = R.string.main_empty_no_cities,
    val isSearchEnabled: Boolean = true,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS
)
