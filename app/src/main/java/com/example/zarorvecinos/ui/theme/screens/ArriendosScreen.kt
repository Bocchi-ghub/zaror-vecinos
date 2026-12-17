package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.model.Roles
import com.example.zarorvecinos.validation.Validacion
import com.example.zarorvecinos.ui.theme.components.FotoVista
import com.example.zarorvecinos.ui.theme.components.Insignia
import com.example.zarorvecinos.ui.theme.components.entradaAnimada

@Composable
fun ArriendosScreen(
    reservas: List<Reserva>, rol: String, usuarioId: Int?, ocupado: Boolean, onNuevaReserva: () -> Unit,
    onEditar: (Reserva) -> Unit, onCancelar: (Reserva) -> Unit, onEliminar: (Reserva) -> Unit,
    onAprobar: (Reserva) -> Unit, onRechazar: (Reserva) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Arriendos de la sede", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.entradaAnimada())
        if (rol == Roles.VECINO) Button(onClick = { onNuevaReserva() }, enabled = !ocupado, modifier = Modifier.fillMaxWidth().entradaAnimada(60)) { Text("Nueva reserva / continuar borrador") }
        if (reservas.isEmpty()) Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().entradaAnimada(100)) {
            Text("No hay reservas. Si hubo un error de lectura, se indicará abajo.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
        }
        reservas.forEachIndexed { indice, r ->
            Card(Modifier.fillMaxWidth().animateContentSize().entradaAnimada((indice * 70).coerceAtMost(420)), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(r.espacio, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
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
                    Text("Solicitante: ${r.nombreSolicitante}", style = MaterialTheme.typography.bodyMedium)
                    Text("${Validacion.mostrarFecha(r.fecha)} · ${r.horaInicio} a ${r.horaTermino}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Asistentes: ${r.asistentes}", style = MaterialTheme.typography.bodyMedium)
                    Text(r.observaciones, style = MaterialTheme.typography.bodyMedium)
                    r.uriFoto?.let { FotoVista(it) }
                    val propia = rol == Roles.VECINO && r.usuarioId == usuarioId
                    if (propia && Estados.vigente(r.estado)) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (r.estado == Estados.SOLICITADA) OutlinedButton(onClick = { onEditar(r) }, enabled = !ocupado) { Text("Editar") }
                        OutlinedButton(onClick = { onCancelar(r) }, enabled = !ocupado) { Text("Cancelar reserva") }
                    }
                    if (rol == Roles.DIRECTIVA) {
                        if (r.estado == Estados.SOLICITADA) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onAprobar(r) }, enabled = !ocupado) { Text("Aprobar") }
                            OutlinedButton(onClick = { onRechazar(r) }, enabled = !ocupado) { Text("Rechazar") }
                        }
                        TextButton(onClick = { onEliminar(r) }, enabled = !ocupado) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
