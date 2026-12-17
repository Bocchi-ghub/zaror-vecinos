package com.example.zarorvecinos.repository

import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Reserva
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ZarorRepositoryTest {
    private val reservas = mockk<ReservaRepository>(relaxed = true)
    private val finanzas = mockk<FinanzasRepository>(relaxed = true)
    private val borradores = mockk<BorradorRepository>(relaxed = true)
    private val repo = ZarorRepository(reservas, finanzas, borradores)
    private val reserva = Reserva(id = 1, nombreSolicitante = "Ana", espacio = "Sede vecinal", fecha = "2099-01-01",
        horaInicio = "10:00", horaTermino = "11:00", asistentes = 3, observaciones = "Reunión")
    private val movimiento = Movimiento(id = 2, concepto = "Cuota", tipo = "INGRESO", monto = 1000, fecha = "2026-11-20")
    private val borrador = Borrador("RESERVA", "{}", 1L)

    @Test fun delegaEnCadaRepositorio() = runTest {
        repo.sincronizar()
        repo.guardar(reserva); repo.cambiarEstado(reserva, "CANCELADA"); repo.eliminarReserva(1)
        repo.guardar(movimiento); repo.eliminarMovimiento(2)
        repo.guardar(borrador); repo.leer("RESERVA"); repo.descartar("RESERVA")
        coVerify {
            reservas.sincronizar(); finanzas.sincronizar()
            reservas.guardar(reserva); reservas.cambiarEstado(reserva, "CANCELADA"); reservas.eliminar(1)
            finanzas.guardar(movimiento); finanzas.eliminar(2)
            borradores.guardar(borrador); borradores.leer("RESERVA"); borradores.descartar("RESERVA")
        }
    }
}
