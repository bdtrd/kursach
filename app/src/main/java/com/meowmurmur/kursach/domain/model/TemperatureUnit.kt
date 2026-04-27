package com.meowmurmur.kursach.domain.model

enum class TemperatureUnit(val storedValue: String) {
    CELSIUS("celsius"),
    FAHRENHEIT("fahrenheit");

    companion object {
        fun fromStoredValue(value: String?): TemperatureUnit {
            return entries.firstOrNull { unit -> unit.storedValue == value } ?: CELSIUS
        }
    }
}
