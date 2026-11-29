package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.model.Roles
import com.example.zarorvecinos.validation.Validacion
import com.example.zarorvecinos.ui.theme.components.FotoVista

@Composable
fun ArriendosScreen(
    reservas: List<Reserva>, rol: String, usuarioId: Int?, ocupado: Boolean, onNuevaReserva: () -> Unit,
    onEditar: (Reserva) -> Unit, onCancelar: (Reserva) -> Unit, onEliminar: (Reserva) -> Unit,
    onAprobar: (Reserva) -> Unit, onRechazar: (Reserva) -> Unit
) {
    Text("Arriendos de la sede", style = MaterialTheme.typography.headlineMedium)
    if (rol == Roles.VECINO) Button(onClick = { onNuevaReserva() }, enabled = !ocupado) { Text("Nueva reserva / continuar borrador") }
    if (reservas.isEmpty()) Text("No hay reservas. Si hubo un error de lectura, se indicará abajo.")
    reservas.forEach { r ->
        Card(Modifier.fillMaxWidth().animateContentSize()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(r.espacio, style = MaterialTheme.typography.titleLarge)
                Text(Estados.etiqueta(r.estado), color = when (r.estado) {
                    Estados.APROBADA -> MaterialTheme.colorScheme.primary
                    Estados.SOLICITADA -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.error
                })
                Text("Solicitante: ${r.nombreSolicitante}")
                Text("${Validacion.mostrarFecha(r.fecha)} · ${r.horaInicio} a ${r.horaTermino}")
                Text("Asistentes: ${r.asistentes}")
                Text(r.observaciones)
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
