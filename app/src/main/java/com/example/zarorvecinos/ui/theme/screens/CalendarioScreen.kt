package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.validation.Validacion
import com.example.zarorvecinos.ui.theme.components.Insignia
import com.example.zarorvecinos.ui.theme.components.entradaAnimada
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** El DatePicker trabaja en milisegundos UTC; se convierte a la fecha yyyy-MM-dd que usan las reservas. */
private val formatoUtc = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }

/** Calendario de Material 3 (DatePicker) y, debajo, los horarios ocupados del día elegido. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(reservas: List<Reserva>) {
    val hoy = remember { formatoUtc.parse(Validacion.hoy())?.time }
    val estado = rememberDatePickerState(initialSelectedDateMillis = hoy)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Calendario de la sede", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.entradaAnimada())
        DatePicker(state = estado, title = null, headline = null, showModeToggle = false)
        val fecha = estado.selectedDateMillis?.let { formatoUtc.format(it) }
        if (fecha != null) {
            Text("Horarios ocupados el ${Validacion.mostrarFecha(fecha)}", style = MaterialTheme.typography.titleMedium)
            val delDia = reservas.filter { it.fecha == fecha && Estados.vigente(it.estado) }.sortedBy { it.horaInicio }
            key(fecha) {
                if (delDia.isEmpty()) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().entradaAnimada()) {
                        Text("Sin reservas: la sede está disponible todo el día.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(16.dp))
                    }
                } else {
                    delDia.forEachIndexed { indice, r ->
                        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().entradaAnimada((indice * 60).coerceAtMost(360))) {
                            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${r.horaInicio} a ${r.horaTermino}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Insignia(
                                    texto = Estados.etiqueta(r.estado),
                                    colorContenedor = when (r.estado) {
                                        Estados.APROBADA -> MaterialTheme.colorScheme.primaryContainer
                                        Estados.SOLICITADA -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.errorContainer
                                    },
                                    colorContenido = when (r.estado) {
                                        Estados.APROBADA -> MaterialTheme.colorScheme.onPrimaryContainer
                                        Estados.SOLICITADA -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
