package com.meowmurmur.kursach.data.local

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.appDataStore by preferencesDataStore(name = "weather_preferences")
