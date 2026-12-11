package com.jorgechavezrnd.sirejapp.data

import com.jorgechavezrnd.sirejapp.data.remote.OpenMeteoApi
import com.jorgechavezrnd.sirejapp.data.remote.createHttpClient
import com.jorgechavezrnd.sirejapp.data.repository.OpenMeteoWeatherRepository
import com.jorgechavezrnd.sirejapp.domain.model.WeatherCondition
import com.jorgechavezrnd.sirejapp.domain.model.WeatherLocation
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class OpenMeteoWeatherRepositoryTest {

    private val sampleJson = """
        {
          "latitude": -17.3895,
          "longitude": -66.1568,
          "generationtime_ms": 0.05,
          "current_units": { "temperature_2m": "°C", "wind_speed_10m": "km/h" },
          "current": {
            "time": "2026-12-11T12:00",
            "interval": 900,
            "temperature_2m": 22.5,
            "wind_speed_10m": 12.3,
            "weather_code": 1
          }
        }
    """.trimIndent()

    private fun repositoryWith(engine: MockEngine) =
        OpenMeteoWeatherRepository(OpenMeteoApi(createHttpClient(engine)))

    @Test
    fun parses_the_current_weather_ignoring_unknown_fields() = runTest {
        var request: HttpRequestData? = null
        val engine = MockEngine { req ->
            request = req
            respond(
                content = sampleJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val weather = repositoryWith(engine).getCurrentWeather(WeatherLocation.Cochabamba)

        assertEquals(22.5, weather.temperature)
        assertEquals(12.3, weather.windSpeed)
        assertEquals(WeatherCondition.MAINLY_CLEAR, weather.condition)
        assertEquals(LocalDateTime(2026, 12, 11, 12, 0), weather.observedAt)

        val url = assertNotNull(request).url
        assertEquals("api.open-meteo.com", url.host)
        assertEquals("/v1/forecast", url.encodedPath)
        assertEquals("-17.3895", url.parameters["latitude"])
        assertEquals("-66.1568", url.parameters["longitude"])
        assertEquals("temperature_2m,wind_speed_10m,weather_code", url.parameters["current"])
        assertEquals(null, url.parameters["current_weather"])
    }

    @Test
    fun server_error_throws() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.InternalServerError) }

        assertFailsWith<Exception> {
            repositoryWith(engine).getCurrentWeather(WeatherLocation.Cochabamba)
        }
    }

    @Test
    fun maps_wmo_codes_to_conditions() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromWmoCode(0))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromWmoCode(63))
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromWmoCode(99))
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromWmoCode(1234))
    }
}
