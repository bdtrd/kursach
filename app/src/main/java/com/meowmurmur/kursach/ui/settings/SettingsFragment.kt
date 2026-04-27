package com.meowmurmur.kursach.ui.settings

import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.WeatherApplication
import com.meowmurmur.kursach.databinding.FragmentSettingsBinding
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import com.meowmurmur.kursach.ui.main.MainUiState
import com.meowmurmur.kursach.ui.main.MainViewModel
import com.meowmurmur.kursach.ui.main.MainViewModelFactory
import kotlinx.coroutines.launch

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            weatherRepository = (requireActivity().application as WeatherApplication).weatherRepository,
            userPreferencesRepository = (requireActivity().application as WeatherApplication).userPreferencesRepository
        )
    }
    private val switchCheckedChangeListener =
        CompoundButton.OnCheckedChangeListener { _, isChecked ->
            viewModel.setTemperatureUnit(useFahrenheit = isChecked)
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSettingsBinding.bind(view)
        setupSwitch()
        observeState()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun setupSwitch() {
        binding.temperatureUnitSwitch.setOnCheckedChangeListener(switchCheckedChangeListener)
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun render(state: MainUiState) {
        val useFahrenheit = state.temperatureUnit == TemperatureUnit.FAHRENHEIT
        binding.temperatureUnitSwitch.setOnCheckedChangeListener(null)
        if (binding.temperatureUnitSwitch.isChecked != useFahrenheit) {
            binding.temperatureUnitSwitch.isChecked = useFahrenheit
        }
        binding.temperatureUnitSwitch.setOnCheckedChangeListener(switchCheckedChangeListener)
        binding.temperatureUnitValueText.setText(
            if (useFahrenheit) {
                R.string.settings_temperature_unit_value_fahrenheit
            } else {
                R.string.settings_temperature_unit_value_celsius
            }
        )
    }
}
