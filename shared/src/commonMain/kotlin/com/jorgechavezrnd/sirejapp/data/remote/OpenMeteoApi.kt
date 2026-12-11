package com.jorgechavezrnd.sirejapp.data.remote

import com.jorgechavezrnd.sirejapp.data.remote.dto.WeatherResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** Open-Meteo forecast API: free and public, no API key needed. */
class OpenMeteoApi(private val client: HttpClient) {

    suspend fun getCurrentWeather(latitude: Double, longitude: Double): WeatherResponseDto =
        client.get(FORECAST_URL) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            // Only the current values the banner shows (replaces the legacy current_weather=true).
            parameter("current", CURRENT_FIELDS)
            // Return "time" in the location's local time zone instead of GMT.
            parameter("timezone", "auto")
        }.body()

    companion object {
        const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        const val CURRENT_FIELDS = "temperature_2m,wind_speed_10m,weather_code"
    }
}
