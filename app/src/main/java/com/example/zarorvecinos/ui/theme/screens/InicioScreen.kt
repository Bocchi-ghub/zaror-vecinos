package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.external.WeatherBannerCard
import com.example.zarorvecinos.ui.theme.components.entradaAnimada

@Composable
fun InicioScreen(
    reservasActivas: Int, cantidadMovimientos: Int, cantidadBorradores: Int,
    puedeReservar: Boolean, ocupado: Boolean, habilitado: Boolean, onNuevaReserva: () -> Unit,
    onFinanzas: () -> Unit, onNotificaciones: () -> Unit, onAjustes: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.entradaAnimada(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tu comunidad, organizada", style = MaterialTheme.typography.headlineMedium)
            Text("MVP académico · Solo datos ficticios · Sincronizado con el servidor", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // Widget de API externa (Open-Meteo)
        WeatherBannerCard(modifier = Modifier.entradaAnimada(60))
        Row(Modifier.entradaAnimada(120), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaEstadistica("Reservas vigentes", reservasActivas, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            TarjetaEstadistica("Movimientos", cantidadMovimientos, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            TarjetaEstadistica("Borradores", cantidadBorradores, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
        }
        if (puedeReservar) Button(onClick = { onNuevaReserva() }, enabled = !ocupado, modifier = Modifier.fillMaxWidth().entradaAnimada(180)) { Text("Reservar sede vecinal") }
        OutlinedButton(onClick = { onFinanzas() }, modifier = Modifier.fillMaxWidth().entradaAnimada(220)) { Text("Consultar finanzas") }
        Card(Modifier.fillMaxWidth().entradaAnimada(260), shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Los avisos llegan solo a este dispositivo, no a todos los vecinos.", style = MaterialTheme.typography.bodyMedium)
                Text(if (habilitado) "Notificaciones habilitadas." else "Notificaciones deshabilitadas. Puedes seguir usando la app.", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Button(onClick = { onNotificaciones() }, modifier = Modifier.fillMaxWidth()) { Text(if (habilitado) "Configurar notificaciones" else "Habilitar notificaciones") }
                TextButton(onClick = { onAjustes() }) { Text("Abrir ajustes de avisos") }
            }
        }
    }
}

/** Tarjeta pequeña de estadística con un acento de color. */
@Composable
private fun TarjetaEstadistica(etiqueta: String, valor: Int, acento: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(10.dp).background(acento, CircleShape))
            Text(valor.toString(), style = MaterialTheme.typography.headlineSmall)
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
