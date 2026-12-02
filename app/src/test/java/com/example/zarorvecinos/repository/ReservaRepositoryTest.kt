package com.example.zarorvecinos.repository

import com.example.zarorvecinos.local.ReservaDao
import com.example.zarorvecinos.local.ReservaEntity
import com.example.zarorvecinos.model.ConflictoReserva
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.network.BackendApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ReservaRepositoryTest {
    private val dao = mockk<ReservaDao>(relaxed = true)
    private val api = mockk<BackendApiService>()
    private val repo = ReservaRepository(dao, api)
    private val nueva = Reserva(nombreSolicitante = "Vecino Demo", espacio = "Sede vecinal", fecha = "2099-10-25",
        horaInicio = "16:00", horaTermino = "18:00", asistentes = 10, observaciones = "Taller comunitario")
    private val guardada = nueva.copy(id = 1)

    private fun errorHttp(codigo: Int) = HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "")))

    @Test fun reservasSeLeenDesdeRoom() = runTest {
        every { dao.reservas() } returns flowOf(listOf(guardada.aEntidad()))
        assertEquals(listOf(guardada), ReservaRepository(dao, api).reservas.first())
    }

    @Test fun sincronizarReemplazaCopiaLocal() = runTest {
        coEvery { api.obtenerReservas() } returns listOf(guardada)
        repo.sincronizar()
        coVerify { dao.reemplazar(listOf(guardada.aEntidad())) }
    }

    @Test fun guardarNuevaCreaEnServidorYBorraBorrador() = runTest {
        coEvery { api.crearReserva(nueva) } returns guardada
        coEvery { api.obtenerReservas() } returns listOf(guardada)
        repo.guardar(nueva)
        coVerify { api.crearReserva(nueva); dao.borrarBorradorReserva(); dao.reemplazar(listOf(guardada.aEntidad())) }
    }

    @Test fun guardarExistenteActualizaSinTocarBorrador() = runTest {
        coEvery { api.actualizarReserva(1, guardada) } returns guardada
        coEvery { api.obtenerReservas() } returns listOf(guardada)
        repo.guardar(guardada)
        coVerify { api.actualizarReserva(1, guardada) }
        coVerify(exactly = 0) { dao.borrarBorradorReserva() }
    }

    @Test fun conflicto409SeConvierteEnConflictoReserva() = runTest {
        coEvery { api.crearReserva(any()) } throws errorHttp(409)
        assertTrue(runCatching { repo.guardar(nueva) }.exceptionOrNull() is ConflictoReserva)
        coVerify(exactly = 0) { dao.reemplazar(any()) }
    }

    @Test fun otrosErroresHttpSePropagan() = runTest {
        coEvery { api.crearReserva(any()) } throws errorHttp(500)
        val error = runCatching { repo.guardar(nueva) }.exceptionOrNull()
        assertEquals(500, (error as HttpException).code())
    }

    @Test fun cambiarEstadoEnviaLaReservaConSuNuevoEstado() = runTest {
        coEvery { api.actualizarReserva(1, any()) } returns guardada.copy(estado = Estados.APROBADA)
        coEvery { api.obtenerReservas() } returns emptyList()
        repo.cambiarEstado(guardada, Estados.APROBADA)
        coVerify { api.actualizarReserva(1, guardada.copy(estado = Estados.APROBADA)); dao.reemplazar(emptyList()) }
    }

    @Test fun sincronizarDevuelveLasReservasQueCambiaronDeEstado() = runTest {
        coEvery { dao.actuales() } returns listOf(guardada.aEntidad(), guardada.copy(id = 2).aEntidad())
        val aprobada = guardada.copy(estado = Estados.APROBADA)
        coEvery { api.obtenerReservas() } returns listOf(aprobada, guardada.copy(id = 2), guardada.copy(id = 3))
        assertEquals(listOf(aprobada), repo.sincronizar())
    }

    @Test fun eliminarBorraEnServidorYSincroniza() = runTest {
        coEvery { api.eliminarReserva(1) } returns Response.success(Unit)
        coEvery { api.obtenerReservas() } returns emptyList()
        repo.eliminar(1)
        coVerify { dao.reemplazar(emptyList()) }
    }

    @Test fun eliminarFallidoLanzaError() = runTest {
        coEvery { api.eliminarReserva(9) } returns Response.error(404, ResponseBody.create(null, ""))
        assertTrue(runCatching { repo.eliminar(9) }.exceptionOrNull() is HttpException)
        coVerify(exactly = 0) { dao.reemplazar(any()) }
    }

    @Test fun mapeoEntidadModeloConservaCampos() {
        val entidad = ReservaEntity(3, "Ana", "Sede vecinal", "2099-01-01", "10:00", "11:00", 4, "Reunión", "CANCELADA", 7, "content://foto", -33.4, -70.6)
        assertEquals(entidad, entidad.aModelo().aEntidad())
    }
}
