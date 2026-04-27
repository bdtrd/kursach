package com.meowmurmur.kursach.data.repository

import com.meowmurmur.kursach.data.local.SavedCityDao
import com.meowmurmur.kursach.data.local.toDomain
import com.meowmurmur.kursach.data.local.toEntity
import com.meowmurmur.kursach.domain.model.DailyForecast
import com.meowmurmur.kursach.domain.model.SavedCity
import com.meowmurmur.kursach.domain.model.WeatherForecast
import com.meowmurmur.kursach.domain.repository.WeatherRepository
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONArray

class DefaultWeatherRepository(
    private val apiKey: String,
    private val httpClient: OkHttpClient,
    private val savedCityDao: SavedCityDao,
    private val ioDispatcher: CoroutineDispatcher
) : WeatherRepository {

    override val savedCities: Flow<List<SavedCity>> = savedCityDao.observeSavedCities()
        .map { savedCityEntities ->
            savedCityEntities.map { savedCityEntity ->
                savedCityEntity.toDomain()
            }
        }
    override val canSearchCities: Boolean = apiKey.isNotBlank()

    override suspend fun resolveCity(query: String): SavedCity? = withContext(ioDispatcher) {
        check(apiKey.isNotBlank()) { "API key is missing" }
        val url = "https://api.api-ninjas.com/v1/city".toHttpUrl()
            .newBuilder()
            .addQueryParameter("name", query)
            .build()
        val request = Request.Builder()
            .url(url)
            .header("X-Api-Key", apiKey)
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (response.isSuccessful.not()) {
                throw IOException("Api-Ninjas request failed with code ${response.code}")
            }
            val responseBody = response.body?.string().orEmpty()
            val citiesJson = JSONArray(responseBody)
            if (citiesJson.length() == 0) {
                return@withContext null
            }
            val cityJson = citiesJson.getJSONObject(0)
            val name = cityJson.getString("name")
            val country = cityJson.optString("country")
            return@withContext SavedCity(
                id = buildCityId(name, country),
                name = name,
                country = country,
                latitude = cityJson.getDouble("latitude"),
                longitude = cityJson.getDouble("longitude")
            )
        }
    }

    override suspend fun saveCity(city: SavedCity) = withContext(ioDispatcher) {
        val nextDisplayOrder = savedCityDao.getMaxDisplayOrder() + 1
        savedCityDao.insert(city.toEntity(displayOrder = nextDisplayOrder))
        Unit
    }

    override suspend fun removeCity(cityId: String) = withContext(ioDispatcher) {
        savedCityDao.deleteById(cityId)
    }

    override suspend fun fetchForecast(city: SavedCity): WeatherForecast = withContext(ioDispatcher) {
        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl()
            .newBuilder()
            .addQueryParameter("latitude", city.latitude.toString())
            .addQueryParameter("longitude", city.longitude.toString())
            .addQueryParameter("current", "temperature_2m,weather_code")
            .addQueryParameter("daily", "weather_code,temperature_2m_max,temperature_2m_min")
            .addQueryParameter("timezone", "auto")
            .addQueryParameter("forecast_days", "7")
            .build()
        val request = Request.Builder()
            .url(url)
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (response.isSuccessful.not()) {
                throw IOException("Open-Meteo request failed with code ${response.code}")
            }
            val rootJson = org.json.JSONObject(response.body?.string().orEmpty())
            val currentJson = rootJson.getJSONObject("current")
            val dailyJson = rootJson.getJSONObject("daily")
            val datesJson = dailyJson.getJSONArray("time")
            val maxTemperaturesJson = dailyJson.getJSONArray("temperature_2m_max")
            val minTemperaturesJson = dailyJson.getJSONArray("temperature_2m_min")
            val weatherCodesJson = dailyJson.getJSONArray("weather_code")
            return@withContext WeatherForecast(
                city = city,
                currentTemperature = currentJson.getDouble("temperature_2m"),
                weatherCode = currentJson.getInt("weather_code"),
                updatedAt = LocalDateTime.parse(currentJson.getString("time")),
                dailyForecasts = buildDailyForecasts(
                    datesJson = datesJson,
                    maxTemperaturesJson = maxTemperaturesJson,
                    minTemperaturesJson = minTemperaturesJson,
                    weatherCodesJson = weatherCodesJson
                )
            )
        }
    }
}

private fun buildDailyForecasts(
    datesJson: JSONArray,
    maxTemperaturesJson: JSONArray,
    minTemperaturesJson: JSONArray,
    weatherCodesJson: JSONArray
): List<DailyForecast> {
    return buildList {
        for (index in 0 until datesJson.length()) {
            add(
                DailyForecast(
                    date = LocalDate.parse(datesJson.getString(index)),
                    maxTemperature = maxTemperaturesJson.getDouble(index),
                    minTemperature = minTemperaturesJson.getDouble(index),
                    weatherCode = weatherCodesJson.getInt(index)
                )
            )
        }
    }
}

private fun buildCityId(name: String, country: String): String {
    return "${name.trim().lowercase()}_${country.trim().uppercase()}"
}
