package com.jorgechavezrnd.sirejapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Response of GET https://api.open-meteo.com/v1/forecast?...&current=temperature_2m,wind_speed_10m,weather_code */
@Serializable
data class WeatherResponseDto(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentWeatherDto,
)

@Serializable
data class CurrentWeatherDto(
    /** °C at 2 m above ground. */
    @SerialName("temperature_2m") val temperature: Double,
    /** km/h at 10 m above ground. */
    @SerialName("wind_speed_10m") val windSpeed: Double,
    @SerialName("weather_code") val weatherCode: Int,
    /** ISO-8601 local date-time without seconds, e.g. "2026-12-11T12:00". */
    val time: String,
)
