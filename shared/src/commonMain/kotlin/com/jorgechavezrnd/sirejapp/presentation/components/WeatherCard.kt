package com.jorgechavezrnd.sirejapp.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jorgechavezrnd.sirejapp.domain.model.CurrentWeather
import com.jorgechavezrnd.sirejapp.presentation.state.WeatherUiState
import kotlin.math.roundToInt

/** Compact banner with the current weather; shows its own loading and error states. */
@Composable
fun WeatherCard(
    state: WeatherUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state) {
                WeatherUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    Text("Consultando el clima…", style = MaterialTheme.typography.bodyMedium)
                }
                is WeatherUiState.Error -> {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                }
                is WeatherUiState.Success -> WeatherInfo(state.locationName, state.weather)
            }
        }
    }
}

@Composable
private fun RowScope.WeatherInfo(locationName: String, weather: CurrentWeather) {
    Text(text = weather.condition.emoji, style = MaterialTheme.typography.headlineMedium)
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = "$locationName · ${weather.condition.description}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Viento ${weather.windSpeed.roundToInt()} km/h · " +
                "Actualizado ${weather.observedAt.hour.twoDigits()}:${weather.observedAt.minute.twoDigits()}",
            style = MaterialTheme.typography.bodySmall,
        )
    }
    Text(
        text = "${weather.temperature.roundToInt()}°C",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
    )
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')
