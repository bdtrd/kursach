package com.meowmurmur.kursach.ui.weather

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.WeatherApplication
import com.meowmurmur.kursach.databinding.FragmentCityWeatherBinding
import com.meowmurmur.kursach.ui.main.MainUiState
import com.meowmurmur.kursach.ui.main.MainViewModel
import com.meowmurmur.kursach.ui.main.MainViewModelFactory
import com.meowmurmur.kursach.ui.main.format.formatTemperature
import com.meowmurmur.kursach.ui.main.format.formatUpdatedAt
import com.meowmurmur.kursach.ui.main.format.weatherCodeToTextRes
import kotlinx.coroutines.launch

class CityWeatherFragment : Fragment(R.layout.fragment_city_weather) {

    private var _binding: FragmentCityWeatherBinding? = null
    private val binding get() = _binding!!
    private val cityId: String by lazy {
        requireArguments().getString("cityId").orEmpty()
    }

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            weatherRepository = (requireActivity().application as WeatherApplication).weatherRepository,
            userPreferencesRepository = (requireActivity().application as WeatherApplication).userPreferencesRepository
        )
    }

    private val dailyForecastAdapter = DailyForecastAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCityWeatherBinding.bind(view)
        setupList()
        observeState()
    }

    override fun onDestroyView() {
        binding.dailyForecastList.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun setupList() {
        binding.dailyForecastList.apply {
            adapter = dailyForecastAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(false)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun render(state: MainUiState) {
        val card = state.cards.firstOrNull { item -> item.city.id == cityId }
        dailyForecastAdapter.updateTemperatureUnit(state.temperatureUnit)
        when {
            card == null -> renderMissingState()
            card.isLoading -> renderLoading(card.city.name)
            card.hasError || card.forecast == null -> renderError(card.city.name)
            else -> renderForecast(
                cityName = card.city.name,
                country = card.city.country,
                forecast = card.forecast,
                state = state
            )
        }
    }

    private fun renderMissingState() {
        binding.stateMessageText.isVisible = true
        binding.stateMessageText.setText(R.string.city_weather_missing_message)
        binding.progressBar.isVisible = false
        binding.contentGroup.isVisible = false
        dailyForecastAdapter.submitList(emptyList())
    }

    private fun renderLoading(cityName: String) {
        binding.cityNameText.text = cityName
        binding.stateMessageText.isVisible = true
        binding.stateMessageText.setText(R.string.city_weather_loading_message)
        binding.progressBar.isVisible = true
        binding.contentGroup.isVisible = false
        dailyForecastAdapter.submitList(emptyList())
    }

    private fun renderError(cityName: String) {
        binding.cityNameText.text = cityName
        binding.stateMessageText.isVisible = true
        binding.stateMessageText.setText(R.string.city_weather_error_message)
        binding.progressBar.isVisible = false
        binding.contentGroup.isVisible = false
        dailyForecastAdapter.submitList(emptyList())
    }

    private fun renderForecast(
        cityName: String,
        country: String,
        forecast: com.meowmurmur.kursach.domain.model.WeatherForecast,
        state: MainUiState
    ) {
        val locale = resources.configuration.locales[0]
        binding.cityNameText.text = cityName
        binding.countryText.text = getString(R.string.item_city_country_format, country.ifBlank { "--" })
        binding.currentTemperatureText.text = getString(
            R.string.item_city_current_temperature,
            formatTemperature(forecast.currentTemperature, state.temperatureUnit)
        )
        binding.currentSummaryText.text = getString(
            R.string.item_city_current_summary,
            getString(weatherCodeToTextRes(forecast.weatherCode))
        )
        binding.updatedAtText.text = getString(
            R.string.item_city_updated_at,
            formatUpdatedAt(forecast.updatedAt, locale)
        )
        binding.stateMessageText.isVisible = false
        binding.progressBar.isVisible = false
        binding.contentGroup.isVisible = true
        dailyForecastAdapter.submitList(forecast.dailyForecasts)
    }
}
