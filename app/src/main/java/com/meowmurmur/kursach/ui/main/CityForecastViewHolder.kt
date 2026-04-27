package com.meowmurmur.kursach.ui.main

import android.content.Context
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.databinding.ItemCityForecastBinding
import com.meowmurmur.kursach.domain.model.DailyForecast
import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.TemperatureUnit
import com.meowmurmur.kursach.domain.model.WeatherForecast
import com.meowmurmur.kursach.ui.main.format.formatDayLabel
import com.meowmurmur.kursach.ui.main.format.formatTemperature
import com.meowmurmur.kursach.ui.main.format.formatUpdatedAt
import com.meowmurmur.kursach.ui.main.format.weatherCodeToTextRes

class CityForecastViewHolder(
    private val binding: ItemCityForecastBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(
        item: ForecastCardUiModel,
        temperatureUnit: TemperatureUnit,
        onRemoveClicked: (SavedCity) -> Unit,
        onCityClicked: (SavedCity) -> Unit
    ) {
        val context = binding.root.context
        val locale = context.resources.configuration.locales[0]
        binding.cityNameText.text = item.city.name
        binding.cityCountryText.text = context.getString(
            R.string.item_city_country_format,
            item.city.country.ifBlank { "--" }
        )
        binding.root.setOnClickListener {
            onCityClicked(item.city)
        }
        binding.removeCityButton.setOnClickListener {
            onRemoveClicked(item.city)
        }
        when {
            item.isLoading -> renderLoading(context)
            item.hasError || item.forecast == null -> renderError(context)
            else -> renderForecast(context, locale, item.forecast, temperatureUnit)
        }
        binding.root.alpha = if (item.isLoading) 0.82f else 1f
    }

    private fun renderLoading(context: Context) {
        binding.currentTemperatureText.text = context.getString(R.string.item_city_unavailable_temperature)
        binding.currentSummaryText.text = context.getString(R.string.item_city_loading)
        binding.currentSummaryText.setTextColor(ContextCompat.getColor(context, R.color.body_text))
        bindPlaceholderDays(context)
        binding.updatedAtText.text = context.getString(R.string.item_city_loading_time)
        binding.updatedAtText.setTextColor(ContextCompat.getColor(context, R.color.muted_text))
    }

    private fun renderError(context: Context) {
        binding.currentTemperatureText.text = context.getString(R.string.item_city_unavailable_temperature)
        binding.currentSummaryText.text = context.getString(R.string.item_city_unavailable_summary)
        binding.currentSummaryText.setTextColor(ContextCompat.getColor(context, R.color.error_text))
        bindPlaceholderDays(context)
        binding.updatedAtText.text = context.getString(R.string.item_city_unavailable_time)
        binding.updatedAtText.setTextColor(ContextCompat.getColor(context, R.color.error_text))
    }

    private fun renderForecast(
        context: Context,
        locale: java.util.Locale,
        forecast: WeatherForecast,
        temperatureUnit: TemperatureUnit
    ) {
        binding.currentTemperatureText.text = context.getString(
            R.string.item_city_current_temperature,
            formatTemperature(forecast.currentTemperature, temperatureUnit)
        )
        binding.currentSummaryText.text = context.getString(
            R.string.item_city_current_summary,
            context.getString(weatherCodeToTextRes(forecast.weatherCode))
        )
        binding.currentSummaryText.setTextColor(ContextCompat.getColor(context, R.color.body_text))
        bindDay(
            binding.dayOneLabelText,
            binding.dayOneValueText,
            forecast.dailyForecasts.getOrNull(0),
            context,
            locale,
            temperatureUnit
        )
        bindDay(
            binding.dayTwoLabelText,
            binding.dayTwoValueText,
            forecast.dailyForecasts.getOrNull(1),
            context,
            locale,
            temperatureUnit
        )
        bindDay(
            binding.dayThreeLabelText,
            binding.dayThreeValueText,
            forecast.dailyForecasts.getOrNull(2),
            context,
            locale,
            temperatureUnit
        )
        binding.updatedAtText.text = context.getString(
            R.string.item_city_updated_at,
            formatUpdatedAt(forecast.updatedAt, locale)
        )
        binding.updatedAtText.setTextColor(ContextCompat.getColor(context, R.color.muted_text))
    }

    private fun bindPlaceholderDays(context: Context) {
        val placeholderLabel = context.getString(R.string.item_city_unavailable_temperature)
        val placeholderValue = context.getString(R.string.item_city_day_placeholder_value)
        binding.dayOneLabelText.text = placeholderLabel
        binding.dayTwoLabelText.text = placeholderLabel
        binding.dayThreeLabelText.text = placeholderLabel
        binding.dayOneValueText.text = placeholderValue
        binding.dayTwoValueText.text = placeholderValue
        binding.dayThreeValueText.text = placeholderValue
    }
}

private fun bindDay(
    labelView: TextView,
    valueView: TextView,
    day: DailyForecast?,
    context: Context,
    locale: java.util.Locale,
    temperatureUnit: TemperatureUnit
) {
    if (day == null) {
        labelView.text = context.getString(R.string.item_city_unavailable_temperature)
        valueView.text = context.getString(R.string.item_city_day_placeholder_value)
        return
    }
    labelView.text = formatDayLabel(day.date, locale)
    valueView.text = context.getString(
        R.string.item_daily_forecast_temperature,
        formatTemperature(day.maxTemperature, temperatureUnit),
        formatTemperature(day.minTemperature, temperatureUnit)
    )
}
