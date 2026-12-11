package com.jorgechavezrnd.sirejapp.presentation.state

import com.jorgechavezrnd.sirejapp.domain.model.CurrentWeather

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val locationName: String, val weather: CurrentWeather) : WeatherUiState
    data class Error(val errorMessage: String) : WeatherUiState
}
