package com.meowmurmur.kursach.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.meowmurmur.kursach.databinding.ItemCityForecastBinding
import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.TemperatureUnit

class CityForecastAdapter(
    private val onRemoveClicked: (SavedCity) -> Unit,
    private val onCityClicked: (SavedCity) -> Unit
) : ListAdapter<ForecastCardUiModel, CityForecastViewHolder>(
    object : DiffUtil.ItemCallback<ForecastCardUiModel>() {
        override fun areItemsTheSame(
            oldItem: ForecastCardUiModel,
            newItem: ForecastCardUiModel
        ): Boolean {
            return oldItem.city.id == newItem.city.id
        }

        override fun areContentsTheSame(
            oldItem: ForecastCardUiModel,
            newItem: ForecastCardUiModel
        ): Boolean {
            return oldItem == newItem
        }
    }
) {

    private var temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS

    fun updateTemperatureUnit(newUnit: TemperatureUnit) {
        if (temperatureUnit == newUnit) {
            return
        }
        temperatureUnit = newUnit
        notifyItemRangeChanged(0, itemCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityForecastViewHolder {
        val binding = ItemCityForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CityForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CityForecastViewHolder, position: Int) {
        holder.bind(getItem(position), temperatureUnit, onRemoveClicked, onCityClicked)
    }
}
