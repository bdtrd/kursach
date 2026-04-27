package com.meowmurmur.kursach.ui.weather

import androidx.recyclerview.widget.RecyclerView
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.databinding.ItemDailyForecastBinding
import com.meowmurmur.kursach.domain.model.DailyForecast
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import com.meowmurmur.kursach.ui.main.format.formatDayLabel
import com.meowmurmur.kursach.ui.main.format.formatTemperature
import com.meowmurmur.kursach.ui.main.format.weatherCodeToTextRes

class DailyForecastViewHolder(
    private val binding: ItemDailyForecastBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: DailyForecast, temperatureUnit: TemperatureUnit) {
        val context = binding.root.context
        val locale = context.resources.configuration.locales[0]
        binding.dayLabelText.text = formatDayLabel(item.date, locale)
        binding.daySummaryText.text = context.getString(weatherCodeToTextRes(item.weatherCode))
        binding.dayTemperatureText.text = context.getString(
            R.string.item_daily_forecast_temperature,
            formatTemperature(item.maxTemperature, temperatureUnit),
            formatTemperature(item.minTemperature, temperatureUnit)
        )
    }
}
