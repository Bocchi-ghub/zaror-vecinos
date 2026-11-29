package com.example.zarorvecinos.repository

import com.example.zarorvecinos.model.Formulario
import org.junit.Assert.assertEquals
import org.junit.Test

class FormularioCodecTest {
    @Test fun codificarYDecodificarConservaDatos() {
        val conFoto = Formulario(tipo = "FINANZAS", id = 4, concepto = "Cuota social", fecha = "20/11/2026",
            monto = "5000", movimiento = "GASTO", foto = "content://foto")
        assertEquals(conFoto, FormularioCodec.decodificar(FormularioCodec.codificar(conFoto)))
        val sinFoto = Formulario(nombre = "Ana", inicio = "10:00", fin = "11:00", asistentes = "3")
        assertEquals(sinFoto, FormularioCodec.decodificar(FormularioCodec.codificar(sinFoto)))
    }
}
