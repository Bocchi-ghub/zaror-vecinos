package com.example.zarorvecinos.external

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Fotograma del estado, para que AnimatedContent lo renderice de forma consistente durante la transición. */
private data class EstadoClima(
    val cargando: Boolean,
    val error: String?,
    val temperatura: String,
    val viento: String
)

@Composable
fun WeatherBannerCard(
    modifier: Modifier = Modifier,
    weatherViewModel: ExternalWeatherViewModel = viewModel()
) {
    val state by weatherViewModel.uiState.collectAsState()
    val snapshot = EstadoClima(
        cargando = state.isLoading,
        error = state.errorMessage,
        temperatura = "${state.temperature}°C",
        viento = "Viento: ${state.windSpeed} km/h"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(targetState = snapshot, modifier = Modifier.fillMaxWidth()) { estado ->
                when {
                    estado.cargando -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Cargando clima del sector...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    }
                    estado.error != null -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = estado.error ?: "Error",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { weatherViewModel.loadWeather() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                    else -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(
                                    text = "Clima en la comunidad",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${estado.temperatura}  |  ${estado.viento}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = { weatherViewModel.loadWeather() }) {
                                Text("Actualizar")
                            }
                        }
                    }
                }
            }
        }
    }
}
