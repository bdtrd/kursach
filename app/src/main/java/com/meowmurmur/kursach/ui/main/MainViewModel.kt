package com.meowmurmur.kursach.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import com.meowmurmur.kursach.domain.repository.UserPreferencesRepository
import com.meowmurmur.kursach.domain.repository.WeatherRepository
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val weatherRepository: WeatherRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            emptyStateResId = emptyStateResId(),
            isSearchEnabled = weatherRepository.canSearchCities
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    init {
        observeSavedCities()
        observeTemperatureUnit()
    }

    fun onQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(query = query)
        }
    }

    fun addCity() {
        viewModelScope.launch {
            val query = uiState.value.query.trim()
            if (query.isBlank()) {
                _messages.emit(R.string.main_message_enter_city)
                return@launch
            }
            if (weatherRepository.canSearchCities.not()) {
                _messages.emit(R.string.main_message_search_disabled)
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    isSearchEnabled = false
                )
            }
            try {
                val city = weatherRepository.resolveCity(query)
                when {
                    city == null -> {
                        restoreIdleState()
                        _messages.emit(R.string.main_message_city_not_found)
                    }

                    weatherRepository.savedCities.first().any { savedCity ->
                        savedCity.id == city.id
                    } -> {
                        restoreIdleState()
                        _messages.emit(R.string.main_message_city_already_added)
                    }

                    else -> {
                        weatherRepository.saveCity(city)
                        _uiState.update { state ->
                            state.copy(query = "")
                        }
                    }
                }
            } catch (_: IOException) {
                restoreIdleState()
                _messages.emit(R.string.main_message_city_search_failed)
            }
        }
    }

    fun removeCity(city: SavedCity) {
        viewModelScope.launch {
            weatherRepository.removeCity(city.id)
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            val cities = weatherRepository.savedCities.first()
            if (cities.isNotEmpty()) {
                refreshCards(cities)
            }
        }
    }

    fun setTemperatureUnit(useFahrenheit: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setTemperatureUnit(
                if (useFahrenheit) {
                    TemperatureUnit.FAHRENHEIT
                } else {
                    TemperatureUnit.CELSIUS
                }
            )
        }
    }

    fun getCard(cityId: String): ForecastCardUiModel? {
        return uiState.value.cards.firstOrNull { card -> card.city.id == cityId }
    }

    private fun observeSavedCities() {
        viewModelScope.launch {
            weatherRepository.savedCities.collectLatest { cities ->
                if (cities.isEmpty()) {
                    _uiState.update { state ->
                        state.copy(
                            cards = emptyList(),
                            isLoading = false,
                            emptyStateResId = emptyStateResId(),
                            isSearchEnabled = weatherRepository.canSearchCities
                        )
                    }
                } else {
                    refreshCards(cities)
                }
            }
        }
    }

    private fun observeTemperatureUnit() {
        viewModelScope.launch {
            userPreferencesRepository.temperatureUnit.collectLatest { unit ->
                _uiState.update { state ->
                    state.copy(temperatureUnit = unit)
                }
            }
        }
    }

    private suspend fun refreshCards(cities: List<SavedCity>) {
        _uiState.update { state ->
            state.copy(
                cards = cities.map { city -> ForecastCardUiModel(city = city, isLoading = true) },
                isLoading = true,
                emptyStateResId = emptyStateResId(),
                isSearchEnabled = false
            )
        }
        val cards = coroutineScope {
            cities.map { city ->
                async { loadCard(city) }
            }.map { deferredCard ->
                deferredCard.await()
            }
        }
        _uiState.update { state ->
            state.copy(
                cards = cards,
                isLoading = false,
                emptyStateResId = emptyStateResId(),
                isSearchEnabled = weatherRepository.canSearchCities
            )
        }
        if (cards.any { card -> card.hasError }) {
            _messages.tryEmit(R.string.main_message_forecast_partially_failed)
        }
    }

    private suspend fun loadCard(city: SavedCity): ForecastCardUiModel {
        return runCatching { weatherRepository.fetchForecast(city) }
            .fold(
                onSuccess = { forecast ->
                    ForecastCardUiModel(
                        city = city,
                        forecast = forecast
                    )
                },
                onFailure = {
                    ForecastCardUiModel(
                        city = city,
                        hasError = true
                    )
                }
            )
    }

    private fun restoreIdleState() {
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                emptyStateResId = emptyStateResId(),
                isSearchEnabled = weatherRepository.canSearchCities
            )
        }
    }

    private fun emptyStateResId(): Int {
        return if (weatherRepository.canSearchCities) {
            R.string.main_empty_no_cities
        } else {
            R.string.main_empty_missing_api_key
        }
    }
}
