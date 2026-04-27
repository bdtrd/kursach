package com.meowmurmur.kursach.ui.addcity

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.WeatherApplication
import com.meowmurmur.kursach.databinding.FragmentAddCityBinding
import com.meowmurmur.kursach.ui.main.CityForecastAdapter
import com.meowmurmur.kursach.ui.main.MainUiState
import com.meowmurmur.kursach.ui.main.MainViewModel
import com.meowmurmur.kursach.ui.main.MainViewModelFactory
import kotlinx.coroutines.launch

class AddCityFragment : Fragment(R.layout.fragment_add_city) {

    private var _binding: FragmentAddCityBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            weatherRepository = (requireActivity().application as WeatherApplication).weatherRepository,
            userPreferencesRepository = (requireActivity().application as WeatherApplication).userPreferencesRepository
        )
    }

    private val cityForecastAdapter = CityForecastAdapter(
        onRemoveClicked = { city -> viewModel.removeCity(city) },
        onCityClicked = { city ->
            openCityWeather(city.id)
        }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAddCityBinding.bind(view)
        setupList()
        setupInput()
        observeState()
    }

    override fun onDestroyView() {
        binding.forecastList.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun setupList() {
        binding.forecastList.apply {
            adapter = cityForecastAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(false)
        }
    }

    private fun setupInput() {
        binding.cityInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                viewModel.addCity()
                true
            } else {
                false
            }
        }
        binding.cityInput.addTextChangedListener(
            onTextChanged = { text, _, _, _ ->
                viewModel.onQueryChanged(text?.toString().orEmpty())
            }
        )
        binding.addCityButton.setOnClickListener {
            hideKeyboard()
            viewModel.addCity()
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
        binding.titleText.setText(R.string.main_title)
        binding.subtitleText.setText(R.string.main_subtitle)
        binding.emptyStateText.setText(state.emptyStateResId)
        binding.progressBar.isVisible = state.isLoading
        binding.forecastList.isVisible = state.cards.isNotEmpty()
        binding.emptyStateText.isVisible = state.cards.isEmpty() && state.isLoading.not()
        binding.cityInput.isEnabled = state.isSearchEnabled
        binding.addCityButton.isEnabled = state.isSearchEnabled && state.query.isNotBlank()
        if (binding.cityInput.text?.toString() != state.query) {
            binding.cityInput.setText(state.query)
            binding.cityInput.setSelection(state.query.length)
        }
        cityForecastAdapter.updateTemperatureUnit(state.temperatureUnit)
        cityForecastAdapter.submitList(state.cards)
    }

    private fun openCityWeather(cityId: String) {
        val navController = findNavController()
        if (navController.currentDestination?.id != R.id.addCityFragment) {
            return
        }
        val cityArguments = Bundle().apply {
            putString("cityId", cityId)
        }
        navController.navigate(R.id.cityWeatherFragment, cityArguments)
    }

    private fun hideKeyboard() {
        val inputMethodManager = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE)
            as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(binding.cityInput.windowToken, 0)
    }
}
