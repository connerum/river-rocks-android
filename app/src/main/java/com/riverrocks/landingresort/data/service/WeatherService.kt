package com.riverrocks.landingresort.data.service

import com.riverrocks.landingresort.data.models.WeatherSnapshot
import kotlinx.coroutines.delay

class WeatherService {
    private var cachedWeather: WeatherSnapshot? = null
    private var lastFetchTime: Long = 0
    private val cacheValidityMs = 300000L // 5 minutes

    suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherSnapshot> {
        return try {
            val currentTime = System.currentTimeMillis()
            cachedWeather?.let {
                if (currentTime - lastFetchTime < cacheValidityMs) {
                    return Result.success(it)
                }
            }

            delay(500)
            val weather = WeatherSnapshot(
                id = "weather_${currentTime}",
                temperatureFahrenheit = 72.0 + (Math.random() * 10 - 5),
                feelsLikeFahrenheit = 70.0 + (Math.random() * 10 - 5),
                condition = listOf("Sunny", "Partly Cloudy", "Cloudy", "Rainy").random(),
                symbolName = "weather_icon",
                windSpeedMPH = 5.0 + (Math.random() * 10),
                humidityPercent = (60 + (Math.random() * 30)).toInt(),
                precipitationInches = 0.0
            )
            cachedWeather = weather
            lastFetchTime = currentTime
            Result.success(weather)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeatherByCity(city: String): Result<WeatherSnapshot> {
        return getWeather(34.0522, -118.2437)
    }
}