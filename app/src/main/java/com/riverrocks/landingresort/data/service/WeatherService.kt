package com.riverrocks.landingresort.data.service

import com.google.gson.JsonParser
import com.riverrocks.landingresort.data.models.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

class WeatherService {
    private var cachedWeather: WeatherSnapshot? = null
    private var lastFetchTime: Long = 0
    private val cacheValidityMs = 300_000L

    suspend fun fetchCurrentWeather(): Result<WeatherSnapshot> {
        return getWeather(33.9922, -86.0014)
    }

    suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val now = System.currentTimeMillis()
            cachedWeather?.let {
                if (now - lastFetchTime < cacheValidityMs) return@runCatching it
            }

            val currentFields = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m"
            val url = buildString {
                append("https://api.open-meteo.com/v1/forecast")
                append("?latitude=$latitude")
                append("&longitude=$longitude")
                append("&current=${URLEncoder.encode(currentFields, "UTF-8")}")
                append("&temperature_unit=fahrenheit")
                append("&wind_speed_unit=mph")
                append("&precipitation_unit=inch")
                append("&timezone=auto")
            }

            val json = URL(url).readText()
            val current = JsonParser.parseString(json).asJsonObject.getAsJsonObject("current")
            val code = current.get("weather_code").asInt
            val isDaylight = current.get("is_day").asInt == 1
            val details = weatherDetails(code, isDaylight)
            val weather = WeatherSnapshot(
                temperatureFahrenheit = current.get("temperature_2m").asDouble.roundToInt(),
                feelsLikeFahrenheit = current.get("apparent_temperature").asDouble.roundToInt(),
                condition = details.first,
                symbolName = details.second,
                windSpeedMPH = current.get("wind_speed_10m").asDouble.roundToInt(),
                humidityPercent = current.get("relative_humidity_2m").asInt,
                precipitationInches = current.get("precipitation").asDouble,
                isDaylight = isDaylight,
                fetchedAt = now,
            )
            cachedWeather = weather
            lastFetchTime = now
            weather
        }
    }

    private fun weatherDetails(code: Int, isDaylight: Boolean): Pair<String, String> {
        return when (code) {
            0 -> if (isDaylight) "Clear" to "sun.max.fill" else "Clear" to "moon.stars.fill"
            1 -> if (isDaylight) "Mostly Clear" to "sun.min.fill" else "Mostly Clear" to "moon.fill"
            2 -> if (isDaylight) "Partly Cloudy" to "cloud.sun.fill" else "Partly Cloudy" to "cloud.moon.fill"
            3 -> "Overcast" to "cloud.fill"
            45, 48 -> "Foggy" to "cloud.fog.fill"
            51, 53, 55, 56, 57 -> "Drizzle" to "cloud.drizzle.fill"
            61, 63, 65, 66, 67, 80, 81, 82 -> "Rain" to "cloud.rain.fill"
            71, 73, 75, 77, 85, 86 -> "Snow" to "cloud.snow.fill"
            95, 96, 99 -> "Thunderstorms" to "cloud.bolt.rain.fill"
            else -> if (isDaylight) "Partly Cloudy" to "cloud.sun.fill" else "Partly Cloudy" to "cloud.moon.fill"
        }
    }
}
