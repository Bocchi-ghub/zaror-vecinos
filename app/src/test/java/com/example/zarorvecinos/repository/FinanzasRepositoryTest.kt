package com.example.zarorvecinos.repository

import com.example.zarorvecinos.local.MovimientoDao
import com.example.zarorvecinos.model.Movimiento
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

class FinanzasRepositoryTest {
    private val dao = mockk<MovimientoDao>(relaxed = true)
    private val api = mockk<BackendApiService>()
    private val repo = FinanzasRepository(dao, api)
    private val nuevo = Movimiento(concepto = "Arriendo de sede", tipo = "INGRESO", monto = 15000, fecha = "2026-11-20")
    private val guardado = nuevo.copy(id = 1)

    @Test fun movimientosSeLeenDesdeRoom() = runTest {
        every { dao.movimientos() } returns flowOf(listOf(guardado.aEntidad()))
        assertEquals(listOf(guardado), FinanzasRepository(dao, api).movimientos.first())
    }

    @Test fun sincronizarReemplazaCopiaLocal() = runTest {
        coEvery { api.obtenerMovimientos() } returns listOf(guardado)
        repo.sincronizar()
        coVerify { dao.reemplazar(listOf(guardado.aEntidad())) }
    }

    @Test fun guardarNuevoCreaEnServidorYBorraBorrador() = runTest {
        coEvery { api.crearMovimiento(nuevo) } returns guardado
        coEvery { api.obtenerMovimientos() } returns listOf(guardado)
        repo.guardar(nuevo)
        coVerify { api.crearMovimiento(nuevo); dao.borrarBorradorFinanzas(); dao.reemplazar(listOf(guardado.aEntidad())) }
    }

    @Test fun guardarExistenteActualizaSinTocarBorrador() = runTest {
        coEvery { api.actualizarMovimiento(1, guardado) } returns guardado
        coEvery { api.obtenerMovimientos() } returns listOf(guardado)
        repo.guardar(guardado)
        coVerify { api.actualizarMovimiento(1, guardado) }
        coVerify(exactly = 0) { dao.borrarBorradorFinanzas() }
    }

    @Test fun eliminarBorraEnServidorYSincroniza() = runTest {
        coEvery { api.eliminarMovimiento(1) } returns Response.success(Unit)
        coEvery { api.obtenerMovimientos() } returns emptyList()
        repo.eliminar(1)
        coVerify { dao.reemplazar(emptyList()) }
    }

    @Test fun eliminarFallidoLanzaError() = runTest {
        coEvery { api.eliminarMovimiento(9) } returns Response.error(404, ResponseBody.create(null, ""))
        assertTrue(runCatching { repo.eliminar(9) }.exceptionOrNull() is HttpException)
        coVerify(exactly = 0) { dao.reemplazar(any()) }
    }
}
