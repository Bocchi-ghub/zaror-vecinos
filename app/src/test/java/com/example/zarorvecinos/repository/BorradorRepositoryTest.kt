package com.example.zarorvecinos.repository

import com.example.zarorvecinos.local.BorradorDao
import com.example.zarorvecinos.local.BorradorEntity
import com.example.zarorvecinos.model.Borrador
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class BorradorRepositoryTest {
    private val dao = mockk<BorradorDao>(relaxed = true)
    private val borrador = Borrador("RESERVA", "{}", 10L)

    @Test fun borradoresSeLeenDesdeRoom() = runTest {
        every { dao.borradores() } returns flowOf(listOf(BorradorEntity("RESERVA", "{}", 10L)))
        assertEquals(listOf(borrador), BorradorRepository(dao).borradores.first())
    }

    @Test fun guardarLeerYDescartar() = runTest {
        val repo = BorradorRepository(dao)
        coEvery { dao.leer("RESERVA") } returns BorradorEntity("RESERVA", "{}", 10L)
        coEvery { dao.leer("FINANZAS") } returns null
        repo.guardar(borrador)
        assertEquals(borrador, repo.leer("RESERVA"))
        assertNull(repo.leer("FINANZAS"))
        repo.descartar("RESERVA")
        coVerify { dao.guardar(BorradorEntity("RESERVA", "{}", 10L)); dao.descartar("RESERVA") }
    }
}
