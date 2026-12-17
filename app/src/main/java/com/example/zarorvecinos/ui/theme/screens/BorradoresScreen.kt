package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.ui.theme.components.entradaAnimada

@Composable
fun BorradoresScreen(borradores: List<Borrador>, ocupado: Boolean, onContinuar: (String) -> Unit, onDescartar: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Borradores", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.entradaAnimada())
        Text("Un borrador por tipo de formulario. Se guarda automáticamente mientras editas.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.entradaAnimada(60))
        if (borradores.isEmpty()) Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().entradaAnimada(100)) {
            Text("No hay borradores pendientes.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
        }
        borradores.forEachIndexed { indice, b ->
            Card(Modifier.fillMaxWidth().animateContentSize().entradaAnimada((indice * 70).coerceAtMost(420)), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (b.tipo == "RESERVA") "Solicitud de reserva" else "Movimiento financiero", style = MaterialTheme.typography.titleMedium)
                    Text("Guardado: ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(b.actualizado))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { onContinuar(b.tipo) }, enabled = !ocupado) { Text("Continuar") }
                    TextButton(onClick = { onDescartar(b.tipo) }, enabled = !ocupado) { Text("Descartar borrador") }
                }
            }
        }
    }
}
