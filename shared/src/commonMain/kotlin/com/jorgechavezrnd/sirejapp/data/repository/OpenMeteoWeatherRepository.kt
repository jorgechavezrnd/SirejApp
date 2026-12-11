package com.jorgechavezrnd.sirejapp.data.repository

import com.jorgechavezrnd.sirejapp.data.remote.OpenMeteoApi
import com.jorgechavezrnd.sirejapp.data.remote.dto.CurrentWeatherDto
import com.jorgechavezrnd.sirejapp.domain.model.CurrentWeather
import com.jorgechavezrnd.sirejapp.domain.model.WeatherCondition
import com.jorgechavezrnd.sirejapp.domain.model.WeatherLocation
import com.jorgechavezrnd.sirejapp.domain.repository.WeatherRepository
import kotlinx.datetime.LocalDateTime

class OpenMeteoWeatherRepository(
    private val api: OpenMeteoApi,
) : WeatherRepository {

    override suspend fun getCurrentWeather(location: WeatherLocation): CurrentWeather =
        api.getCurrentWeather(location.latitude, location.longitude).current.toDomain()
}

private fun CurrentWeatherDto.toDomain() = CurrentWeather(
    temperature = temperature,
    windSpeed = windSpeed,
    condition = WeatherCondition.fromWmoCode(weatherCode),
    // ISO-8601 parsing; seconds are optional, so "2026-12-11T12:00" is valid.
    observedAt = LocalDateTime.parse(time),
)
