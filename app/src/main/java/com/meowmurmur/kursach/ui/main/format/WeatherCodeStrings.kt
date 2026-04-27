package com.meowmurmur.kursach.ui.main.format

import androidx.annotation.StringRes
import com.meowmurmur.kursach.R

@StringRes
fun weatherCodeToTextRes(weatherCode: Int): Int {
    return when (weatherCode) {
        0 -> R.string.weather_code_clear_sky
        1 -> R.string.weather_code_mainly_clear
        2 -> R.string.weather_code_partly_cloudy
        3 -> R.string.weather_code_overcast
        45 -> R.string.weather_code_fog
        48 -> R.string.weather_code_depositing_rime_fog
        51 -> R.string.weather_code_drizzle_light
        53 -> R.string.weather_code_drizzle_moderate
        55 -> R.string.weather_code_drizzle_dense
        56 -> R.string.weather_code_freezing_drizzle_light
        57 -> R.string.weather_code_freezing_drizzle_dense
        61 -> R.string.weather_code_rain_slight
        63 -> R.string.weather_code_rain_moderate
        65 -> R.string.weather_code_rain_heavy
        66 -> R.string.weather_code_freezing_rain_light
        67 -> R.string.weather_code_freezing_rain_heavy
        71 -> R.string.weather_code_snow_slight
        73 -> R.string.weather_code_snow_moderate
        75 -> R.string.weather_code_snow_heavy
        77 -> R.string.weather_code_snow_grains
        80 -> R.string.weather_code_rain_showers_slight
        81 -> R.string.weather_code_rain_showers_moderate
        82 -> R.string.weather_code_rain_showers_violent
        85 -> R.string.weather_code_snow_showers_slight
        86 -> R.string.weather_code_snow_showers_heavy
        95 -> R.string.weather_code_thunderstorm
        96 -> R.string.weather_code_thunderstorm_slight_hail
        99 -> R.string.weather_code_thunderstorm_heavy_hail
        else -> R.string.weather_code_unknown
    }
}
