package com.meowmurmur.kursach

import android.app.Application
import androidx.room.Room
import com.meowmurmur.kursach.data.local.UserPreferencesStore
import com.meowmurmur.kursach.data.local.WeatherDatabase
import com.meowmurmur.kursach.data.repository.DefaultUserPreferencesRepository
import com.meowmurmur.kursach.data.repository.DefaultWeatherRepository
import com.meowmurmur.kursach.domain.repository.UserPreferencesRepository
import com.meowmurmur.kursach.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient

class WeatherApplication : Application() {

    lateinit var weatherRepository: WeatherRepository
        private set
    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val httpClient = OkHttpClient()
        val weatherDatabase = Room.databaseBuilder(
            this,
            WeatherDatabase::class.java,
            "weather.db"
        ).build()

        weatherRepository = DefaultWeatherRepository(
            apiKey = BuildConfig.API_NINJAS_KEY,
            httpClient = httpClient,
            savedCityDao = weatherDatabase.savedCityDao(),
            ioDispatcher = Dispatchers.IO
        )
        userPreferencesRepository = DefaultUserPreferencesRepository(
            userPreferencesStore = UserPreferencesStore(this)
        )
    }
}
