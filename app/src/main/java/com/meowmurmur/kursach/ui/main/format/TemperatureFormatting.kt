package com.meowmurmur.kursach.ui.main.format

import com.meowmurmur.kursach.domain.model.TemperatureUnit
import kotlin.math.roundToInt

fun formatTemperature(value: Double, unit: TemperatureUnit): String {
    val displayedValue = when (unit) {
        TemperatureUnit.CELSIUS -> value
        TemperatureUnit.FAHRENHEIT -> value * 9 / 5 + 32
    }
    return when (unit) {
        TemperatureUnit.CELSIUS -> "${displayedValue.roundToInt()}\u00B0"
        TemperatureUnit.FAHRENHEIT -> "${displayedValue.roundToInt()}\u00B0F"
    }
}
