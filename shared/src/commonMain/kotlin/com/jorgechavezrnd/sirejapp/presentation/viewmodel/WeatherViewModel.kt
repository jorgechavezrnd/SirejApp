package com.jorgechavezrnd.sirejapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorgechavezrnd.sirejapp.domain.model.WeatherLocation
import com.jorgechavezrnd.sirejapp.domain.repository.WeatherRepository
import com.jorgechavezrnd.sirejapp.presentation.state.WeatherUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads the current weather for the banner of the case list.
 * It is separate from [CaseListViewModel] so a network failure never affects the case list.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val location: WeatherLocation = WeatherLocation.Cochabamba,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadWeather()
    }

    /** Fetches the weather again; also used by the "Reintentar" button of the banner. */
    fun loadWeather() {
        loadJob?.cancel()
        _uiState.value = WeatherUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = try {
                WeatherUiState.Success(
                    locationName = location.name,
                    weather = repository.getCurrentWeather(location),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Network/parsing messages are technical; the banner shows a friendly one.
                WeatherUiState.Error("No se pudo obtener el clima de ${location.name}")
            }
        }
    }
}
