package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.validation.Validacion
import com.example.zarorvecinos.ui.theme.components.FotoVista
import com.example.zarorvecinos.ui.theme.components.Insignia
import com.example.zarorvecinos.ui.theme.components.entradaAnimada
import com.example.zarorvecinos.ui.theme.components.pesos

@Composable
fun FinanzasScreen(
    movimientos: List<Movimiento>, puedeEditar: Boolean, ocupado: Boolean, onNuevoMovimiento: () -> Unit,
    onEditar: (Movimiento) -> Unit, onEliminar: (Movimiento) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Transparencia financiera", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.entradaAnimada())
        val ingresos = movimientos.filter { it.tipo == "INGRESO" }.sumOf { it.monto }
        val gastos = movimientos.filter { it.tipo == "GASTO" }.sumOf { it.monto }
        Card(Modifier.fillMaxWidth().entradaAnimada(60), shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ingresos: ${pesos(ingresos)}", style = MaterialTheme.typography.bodyMedium)
                Text("Gastos: ${pesos(gastos)}", style = MaterialTheme.typography.bodyMedium)
                Text("Saldo: ${pesos(ingresos - gastos)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (puedeEditar) Button(onClick = { onNuevoMovimiento() }, enabled = !ocupado, modifier = Modifier.fillMaxWidth().entradaAnimada(120)) { Text("Registrar movimiento / continuar borrador") }
        Text("Registro informativo. No realiza cobros ni transferencias.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.entradaAnimada(150))
        if (movimientos.isEmpty()) Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().entradaAnimada(150)) {
            Text("Aún no hay movimientos registrados.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
        }
        movimientos.forEachIndexed { indice, m ->
            Card(Modifier.fillMaxWidth().animateContentSize().entradaAnimada((indice * 70).coerceAtMost(420)), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(m.concepto, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Insignia(
                            texto = m.tipo,
                            colorContenedor = if (m.tipo == "INGRESO") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            colorContenido = if (m.tipo == "INGRESO") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Text(pesos(m.monto), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = if (m.tipo == "INGRESO") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Text(Validacion.mostrarFecha(m.fecha), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    m.uriFoto?.let { FotoVista(it) }
                    if (puedeEditar) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEditar(m) }, enabled = !ocupado) { Text("Editar") }
                        TextButton(onClick = { onEliminar(m) }, enabled = !ocupado) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
