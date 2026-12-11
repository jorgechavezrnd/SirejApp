package com.jorgechavezrnd.sirejapp.domain.model

import kotlinx.datetime.LocalDateTime

/** A place whose weather is shown on the main screen. */
data class WeatherLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
) {
    companion object {
        val Cochabamba = WeatherLocation(name = "Cochabamba", latitude = -17.3895, longitude = -66.1568)
    }
}

/** Current weather at a [WeatherLocation]. */
data class CurrentWeather(
    /** Temperature in °C. */
    val temperature: Double,
    /** Wind speed in km/h. */
    val windSpeed: Double,
    val condition: WeatherCondition,
    /** Local time of the observation (the API is called with timezone=auto). */
    val observedAt: LocalDateTime,
)

/** Groups the WMO weather codes returned by Open-Meteo into readable conditions. */
enum class WeatherCondition(val description: String, val emoji: String) {
    CLEAR("Despejado", "☀️"),
    MAINLY_CLEAR("Mayormente despejado", "🌤️"),
    PARTLY_CLOUDY("Parcialmente nublado", "⛅"),
    OVERCAST("Nublado", "☁️"),
    FOG("Niebla", "🌫️"),
    DRIZZLE("Llovizna", "🌦️"),
    RAIN("Lluvia", "🌧️"),
    SNOW("Nieve", "❄️"),
    SHOWERS("Chubascos", "🌦️"),
    THUNDERSTORM("Tormenta", "⛈️"),
    UNKNOWN("Condición desconocida", "🌡️");

    companion object {
        /** See the "WMO Weather interpretation codes" table in the Open-Meteo docs. */
        fun fromWmoCode(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1 -> MAINLY_CLEAR
            2 -> PARTLY_CLOUDY
            3 -> OVERCAST
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 65, 66, 67 -> RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            80, 81, 82 -> SHOWERS
            95, 96, 99 -> THUNDERSTORM
            else -> UNKNOWN
        }
    }
}
