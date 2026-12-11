package com.jorgechavezrnd.sirejapp.presentation

import com.jorgechavezrnd.sirejapp.domain.model.CurrentWeather
import com.jorgechavezrnd.sirejapp.domain.model.WeatherCondition
import com.jorgechavezrnd.sirejapp.domain.model.WeatherLocation
import com.jorgechavezrnd.sirejapp.domain.repository.WeatherRepository
import com.jorgechavezrnd.sirejapp.presentation.state.WeatherUiState
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class) // setMain, resetMain, UnconfinedTestDispatcher
class WeatherViewModelTest {

    private val sampleWeather = CurrentWeather(
        temperature = 22.5,
        windSpeed = 12.3,
        condition = WeatherCondition.MAINLY_CLEAR,
        observedAt = LocalDateTime(2026, 12, 11, 12, 0),
    )

    /** Fails while [shouldFail] is true; counts the calls. */
    private class FakeWeatherRepository(
        private val weather: CurrentWeather,
        var shouldFail: Boolean = false,
    ) : WeatherRepository {
        var calls = 0
        val requestedLocations = mutableListOf<WeatherLocation>()

        override suspend fun getCurrentWeather(location: WeatherLocation): CurrentWeather {
            calls++
            requestedLocations += location
            if (shouldFail) error("Sin conexión")
            return weather
        }
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loads_weather_on_start() {
        val repository = FakeWeatherRepository(sampleWeather)

        val viewModel = WeatherViewModel(repository)

        val state = assertIs<WeatherUiState.Success>(viewModel.uiState.value)
        assertEquals("Cochabamba", state.locationName)
        assertEquals(sampleWeather, state.weather)
        assertEquals(listOf(WeatherLocation.Cochabamba), repository.requestedLocations)
    }

    @Test
    fun failure_shows_error_and_retry_recovers() {
        val repository = FakeWeatherRepository(sampleWeather, shouldFail = true)
        val viewModel = WeatherViewModel(repository)

        assertIs<WeatherUiState.Error>(viewModel.uiState.value)

        repository.shouldFail = false
        viewModel.loadWeather()

        assertIs<WeatherUiState.Success>(viewModel.uiState.value)
        assertEquals(2, repository.calls)
    }
}
