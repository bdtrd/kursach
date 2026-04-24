package com.meowmurmur.kursach.ui.main.format

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

fun formatDayLabel(date: LocalDate, locale: Locale): String {
    val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
    return label.replaceFirstChar { character ->
        if (character.isLowerCase()) {
            character.titlecase(locale)
        } else {
            character.toString()
        }
    }
}

fun formatUpdatedAt(dateTime: LocalDateTime, locale: Locale): String {
    return dateTime.format(DateTimeFormatter.ofPattern("HH:mm", locale))
}
