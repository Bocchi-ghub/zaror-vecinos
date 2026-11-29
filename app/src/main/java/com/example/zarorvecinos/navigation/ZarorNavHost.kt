package com.example.zarorvecinos.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.model.Roles
import com.example.zarorvecinos.ui.theme.screens.CalendarioScreen
import com.example.zarorvecinos.viewmodel.Pantalla
import com.example.zarorvecinos.viewmodel.ZarorViewModel
import com.example.zarorvecinos.ui.theme.screens.ArriendosScreen
import com.example.zarorvecinos.ui.theme.screens.BorradoresScreen
import com.example.zarorvecinos.ui.theme.screens.FinanzasScreen
import com.example.zarorvecinos.ui.theme.components.FormularioAcciones
import com.example.zarorvecinos.ui.theme.screens.NuevaReservaScreen
import com.example.zarorvecinos.ui.theme.screens.NuevoMovimientoScreen
import com.example.zarorvecinos.ui.theme.screens.InicioScreen

@Composable
fun ZarorNavHost(
    p: Pantalla,
    reservas: List<Reserva>, movimientos: List<Movimiento>, borradores: List<Borrador>,
    vm: ZarorViewModel, rol: String, usuarioId: Int?, habilitado: Boolean,
    onNotificaciones: () -> Unit, onAjustes: () -> Unit,
    onCancelar: (Reserva) -> Unit, onDescartar: (String) -> Unit,
    onEliminarReserva: (Reserva) -> Unit, onEliminarMovimiento: (Movimiento) -> Unit
) {
    if (p.formulario != null) {
        val acciones = FormularioAcciones(
            onCambiar = vm::cambiar, onCaptura = vm::captura,
            onFoto = vm::foto, onRevisar = vm::revisar, onSalir = { vm.salir() },
            onCerrarResumen = vm::cerrarResumen, onGuardar = vm::guardar
        )
        if (p.formulario.tipo == "RESERVA") NuevaReservaScreen(p, acciones)
        else NuevoMovimientoScreen(p, acciones)
    } else when (p.seccion) {
        "INICIO" -> InicioScreen(
            reservasActivas = reservas.count { Estados.vigente(it.estado) }, cantidadMovimientos = movimientos.size,
            cantidadBorradores = borradores.size, puedeReservar = rol == Roles.VECINO, ocupado = p.ocupado, habilitado = habilitado,
            onNuevaReserva = { vm.abrir("RESERVA") }, onFinanzas = { vm.seccion("FINANZAS") },
            onNotificaciones = onNotificaciones, onAjustes = onAjustes
        )
        "RESERVAS" -> ArriendosScreen(reservas, rol, usuarioId, p.ocupado, { vm.abrir("RESERVA") }, { vm.editar(it) }, onCancelar,
            onEliminarReserva, vm::aprobar, vm::rechazar)
        "CALENDARIO" -> CalendarioScreen(reservas)
        "FINANZAS" -> FinanzasScreen(movimientos, rol == Roles.TESORERIA, p.ocupado, { vm.abrir("FINANZAS") }, { vm.editar(it) }, onEliminarMovimiento)
        "BORRADORES" -> BorradoresScreen(borradores, p.ocupado, { vm.abrir(it) }, onDescartar)
    }
}
