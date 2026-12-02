package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.validation.Validacion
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
    Text("Calendario de la sede", style = MaterialTheme.typography.headlineMedium)
    DatePicker(state = estado, title = null, headline = null, showModeToggle = false)
    val fecha = estado.selectedDateMillis?.let { formatoUtc.format(it) } ?: return
    Text("Horarios ocupados el ${Validacion.mostrarFecha(fecha)}", style = MaterialTheme.typography.titleMedium)
    val delDia = reservas.filter { it.fecha == fecha && Estados.vigente(it.estado) }.sortedBy { it.horaInicio }
    if (delDia.isEmpty()) Text("Sin reservas: la sede está disponible todo el día.")
    delDia.forEach { Text("${it.horaInicio} a ${it.horaTermino} · ${Estados.etiqueta(it.estado)}") }
}
