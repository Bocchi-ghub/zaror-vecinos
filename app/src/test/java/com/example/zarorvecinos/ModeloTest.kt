package com.example.zarorvecinos

import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Roles
import org.junit.Assert.*
import org.junit.Test

class ModeloTest {
    @Test fun estadosDeReserva() {
        assertEquals(listOf("Solicitada", "Aprobada", "Rechazada", "Cancelada", "OTRO"),
            listOf(Estados.SOLICITADA, Estados.APROBADA, Estados.RECHAZADA, Estados.CANCELADA, "OTRO").map(Estados::etiqueta))
        assertTrue(Estados.vigente(Estados.SOLICITADA) && Estados.vigente(Estados.APROBADA))
        assertFalse(Estados.vigente(Estados.RECHAZADA) || Estados.vigente(Estados.CANCELADA))
    }

    @Test fun perfiles() {
        assertEquals(listOf("Vecino/a", "Directiva", "Tesorería", "OTRO"),
            listOf(Roles.VECINO, Roles.DIRECTIVA, Roles.TESORERIA, "OTRO").map(Roles::etiqueta))
    }
}
