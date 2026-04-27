package com.meowmurmur.kursach.ui.weather

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.meowmurmur.kursach.databinding.ItemDailyForecastBinding
import com.meowmurmur.kursach.domain.model.DailyForecast
import com.meowmurmur.kursach.domain.model.TemperatureUnit

class DailyForecastAdapter : ListAdapter<DailyForecast, DailyForecastViewHolder>(
    object : DiffUtil.ItemCallback<DailyForecast>() {
        override fun areItemsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
            return oldItem.date == newItem.date
        }

        override fun areContentsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyForecastViewHolder {
        val binding = ItemDailyForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DailyForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyForecastViewHolder, position: Int) {
        holder.bind(getItem(position), temperatureUnit)
    }
}
