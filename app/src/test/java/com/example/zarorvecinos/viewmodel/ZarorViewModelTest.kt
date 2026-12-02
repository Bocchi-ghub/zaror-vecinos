package com.example.zarorvecinos.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.example.zarorvecinos.MainDispatcherRule
import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.model.ConflictoReserva
import com.example.zarorvecinos.model.Formulario
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.network.SesionActual
import com.example.zarorvecinos.native.NotificacionesManager
import com.example.zarorvecinos.repository.FormularioCodec
import com.example.zarorvecinos.repository.ZarorRepository
import com.example.zarorvecinos.validation.Validacion
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ZarorViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<ZarorRepository>(relaxed = true)
    private val avisos = mockk<NotificacionesManager>(relaxed = true)
    private val reserva = Reserva(id = 7, nombreSolicitante = "Vecino Demo", espacio = "Sede vecinal", fecha = "2099-10-25",
        horaInicio = "16:00", horaTermino = "18:00", asistentes = 10, observaciones = "Taller comunitario")
    private val movimiento = Movimiento(id = 3, concepto = "Arriendo de sede", tipo = "GASTO", monto = 15000, fecha = Validacion.hoy())
    private val formReserva = Formulario(tipo = "RESERVA", nombre = "Vecino Demo", concepto = "Taller comunitario",
        fecha = "25/10/2099", inicio = "16:00", fin = "18:00", asistentes = "10")
    private val formMovimiento = Formulario(tipo = "FINANZAS", concepto = "Arriendo de sede",
        fecha = Validacion.mostrarFecha(Validacion.hoy()), monto = "15000", movimiento = "INGRESO")

    @Before fun setUp() {
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
        every { repo.reservas } returns flowOf(listOf(reserva))
        every { repo.movimientos } returns flowOf(listOf(movimiento))
        every { repo.borradores } returns flowOf(emptyList())
        coEvery { repo.leer(any()) } returns null
    }

    @After fun tearDown() = unmockkStatic(Log::class)

    private fun crear(saved: SavedStateHandle = SavedStateHandle()) =
        ZarorViewModel(mockk<Application>(relaxed = true), saved, repo, avisos)

    /** Abre un formulario nuevo y lo llena con los datos indicados. */
    private fun TestScope.llenar(vm: ZarorViewModel, f: Formulario) {
        vm.abrir(f.tipo); advanceUntilIdle()
        vm.cambiar { f }; advanceUntilIdle()
    }

    @Test fun exponeLosDatosDelRepositorio() = runTest {
        val vm = crear()
        backgroundScope.launch { vm.reservas.collect {} }
        backgroundScope.launch { vm.movimientos.collect {} }
        backgroundScope.launch { vm.borradores.collect {} }
        advanceUntilIdle()
        assertEquals(listOf(reserva), vm.reservas.value)
        assertEquals(listOf(movimiento), vm.movimientos.value)
        assertEquals(emptyList<Borrador>(), vm.borradores.value)
    }

    @Test fun errorAlLeerDatosLocalesSeMuestra() = runTest {
        every { repo.reservas } returns flow { throw IllegalStateException("db") }
        val vm = crear()
        backgroundScope.launch { vm.reservas.collect {} }
        advanceUntilIdle()
        assertTrue(vm.reservas.value.isEmpty())
        assertTrue(vm.pantalla.value.error!!.startsWith("No se pudo completar"))
    }

    @Test fun restauraFormularioDesdeEstadoGuardado() {
        val saved = SavedStateHandle(mapOf("formulario" to FormularioCodec.codificar(Formulario(nombre = "Ana"))))
        assertEquals("Ana", crear(saved).pantalla.value.formulario?.nombre)
    }

    @Test fun abrirSinBorradorCreaFormularioVacio() = runTest {
        val vm = crear()
        vm.abrir("RESERVA"); advanceUntilIdle()
        assertEquals(Formulario(tipo = "RESERVA"), vm.pantalla.value.formulario)
    }

    @Test fun abrirConBorradorLoRecupera() = runTest {
        coEvery { repo.leer("RESERVA") } returns Borrador("RESERVA", FormularioCodec.codificar(Formulario(nombre = "Ana")), 1L)
        val vm = crear()
        vm.abrir("RESERVA"); advanceUntilIdle()
        assertEquals("Ana", vm.pantalla.value.formulario?.nombre)
    }

    @Test fun mientrasEstaOcupadoIgnoraNuevasAcciones() = runTest {
        val vm = crear()
        vm.abrir("RESERVA"); vm.abrir("RESERVA")
        assertTrue(vm.pantalla.value.ocupado)
        vm.cambiar { it.copy(nombre = "Ana") }
        advanceUntilIdle()
        coVerify(exactly = 1) { repo.leer("RESERVA") }
        assertFalse(vm.pantalla.value.ocupado)
        assertEquals("", vm.pantalla.value.formulario?.nombre)
    }

    @Test fun cambiarGuardaBorradorAutomaticamente() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        coVerify { repo.guardar(match<Borrador> { it.tipo == "RESERVA" }) }
    }

    @Test fun cambiarSinDatosDescartaBorrador() = runTest {
        val vm = crear()
        llenar(vm, Formulario(tipo = "RESERVA"))
        coVerify { repo.descartar("RESERVA") }
    }

    @Test fun errorAlGuardarBorradorSeMuestra() = runTest {
        coEvery { repo.guardar(any<Borrador>()) } throws IllegalStateException("disco")
        val vm = crear()
        llenar(vm, formReserva)
        assertNotNull(vm.pantalla.value.error)
    }

    @Test fun cambiarSinFormularioNoHaceNada() {
        val vm = crear()
        vm.cambiar { it.copy(nombre = "Ana") }
        assertNull(vm.pantalla.value.formulario)
    }

    @Test fun revisarConErroresMarcaCamposYNoMuestraResumen() = runTest {
        val vm = crear()
        vm.abrir("RESERVA"); advanceUntilIdle()
        vm.revisar()
        assertFalse(vm.pantalla.value.resumen)
        assertTrue(vm.pantalla.value.errores.containsKey("nombre"))
        vm.cambiar { it.copy(nombre = "Vecino Demo") }
        assertFalse(vm.pantalla.value.errores.containsKey("nombre"))
    }

    @Test fun revisarSinErroresMuestraResumenYSePuedeCerrar() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        vm.revisar()
        assertTrue(vm.pantalla.value.resumen)
        vm.cerrarResumen()
        assertFalse(vm.pantalla.value.resumen)
    }

    @Test fun guardarSinResumenNoEnviaNada() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        vm.guardar(); advanceUntilIdle()
        coVerify(exactly = 0) { repo.guardar(any<Reserva>()) }
    }

    @Test fun guardarReservaNuevaLaEnviaAlRepositorio() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        vm.revisar(); vm.guardar(); advanceUntilIdle()
        coVerify { repo.guardar(reserva.copy(id = 0)) }
        val p = vm.pantalla.value
        assertNull(p.formulario)
        assertEquals("RESERVAS", p.seccion)
        assertEquals("Registro guardado correctamente.", p.mensaje)
    }

    @Test fun guardarMovimientoNuevoPublicaAviso() = runTest {
        val vm = crear()
        llenar(vm, formMovimiento)
        vm.revisar(); vm.guardar(); advanceUntilIdle()
        coVerify { repo.guardar(Movimiento(concepto = "Arriendo de sede", tipo = "INGRESO", monto = 15000, fecha = Validacion.hoy())) }
        verify { avisos.publicar(any(), "Nuevo movimiento financiero", any(), "FINANZAS") }
        assertEquals("FINANZAS", vm.pantalla.value.seccion)
    }

    @Test fun conflictoDeHorarioMuestraMensaje() = runTest {
        coEvery { repo.guardar(any<Reserva>()) } throws ConflictoReserva()
        val vm = crear()
        llenar(vm, formReserva)
        vm.revisar(); vm.guardar(); advanceUntilIdle()
        assertEquals("La sede ya está reservada en ese horario.", vm.pantalla.value.error)
        assertNotNull(vm.pantalla.value.formulario)
    }

    @Test fun editarReservaPrecargaFormularioYGuardaConSuId() = runTest {
        val vm = crear()
        vm.editar(reserva)
        val f = vm.pantalla.value.formulario!!
        assertEquals(7, f.id)
        assertEquals("25/10/2099", f.fecha)
        assertEquals("10", f.asistentes)
        vm.cambiar { it.copy(asistentes = "12") }; advanceUntilIdle()
        vm.revisar(); vm.guardar(); advanceUntilIdle()
        coVerify { repo.guardar(reserva.copy(asistentes = 12)) }
        coVerify(exactly = 0) { repo.guardar(any<Borrador>()) }
    }

    @Test fun editarMovimientoNoPublicaAviso() = runTest {
        val vm = crear()
        vm.editar(movimiento)
        assertEquals("GASTO", vm.pantalla.value.formulario?.movimiento)
        vm.revisar(); vm.guardar(); advanceUntilIdle()
        coVerify { repo.guardar(movimiento) }
        verify(exactly = 0) { avisos.publicar(any(), any(), any(), any()) }
    }

    @Test fun editarMientrasEstaOcupadoNoHaceNada() = runTest {
        val vm = crear()
        vm.abrir("FINANZAS")
        vm.editar(reserva)
        advanceUntilIdle()
        assertEquals("FINANZAS", vm.pantalla.value.formulario?.tipo)
    }

    @Test fun salirGuardaBorradorYAvisaUnaSolaVez() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        vm.salir(); advanceUntilIdle()
        assertNull(vm.pantalla.value.formulario)
        assertEquals("Borrador guardado.", vm.pantalla.value.mensaje)
        assertEquals("RESERVAS", vm.pantalla.value.seccion)
        llenar(vm, formReserva)
        vm.salir("INICIO"); advanceUntilIdle()
        assertEquals("INICIO", vm.pantalla.value.seccion)
        verify(exactly = 1) { avisos.publicar(101, any(), any(), "BORRADORES") }
    }

    @Test fun salirSinDatosDescartaBorrador() = runTest {
        val vm = crear()
        vm.abrir("FINANZAS"); advanceUntilIdle()
        vm.salir(); advanceUntilIdle()
        coVerify { repo.descartar("FINANZAS") }
        assertNull(vm.pantalla.value.mensaje)
        assertEquals("FINANZAS", vm.pantalla.value.seccion)
    }

    @Test fun salirDeUnaEdicionNoGuardaBorrador() = runTest {
        val vm = crear()
        vm.editar(movimiento)
        vm.salir(); advanceUntilIdle()
        assertNull(vm.pantalla.value.formulario)
        assertNull(vm.pantalla.value.mensaje)
        coVerify(exactly = 0) { repo.guardar(any<Borrador>()) }
    }

    @Test fun salirSinFormularioNoHaceNada() {
        val vm = crear()
        vm.salir()
        assertFalse(vm.pantalla.value.ocupado)
    }

    @Test fun cambiarDeSeccionConFormularioAbiertoLoGuardaYNavega() = runTest {
        val vm = crear()
        llenar(vm, formReserva)
        vm.seccion("INICIO"); advanceUntilIdle()
        assertNull(vm.pantalla.value.formulario)
        assertEquals("INICIO", vm.pantalla.value.seccion)
    }

    @Test fun cambiarDeSeccionSincronizaConElServidor() = runTest {
        val vm = crear()
        vm.seccion("FINANZAS"); advanceUntilIdle()
        assertEquals("FINANZAS", vm.pantalla.value.seccion)
        coVerify { repo.sincronizar() }
    }

    @Test fun sinConexionAlSincronizarMuestraMensaje() = runTest {
        coEvery { repo.sincronizar() } throws IOException("sin red")
        val vm = crear()
        vm.sincronizar(); advanceUntilIdle()
        assertTrue(vm.pantalla.value.error!!.startsWith("No se pudo conectar con el servidor"))
        vm.limpiarError()
        assertNull(vm.pantalla.value.error)
    }

    @Test fun segundoPlanoGuardaBorradorSoloSiCorresponde() = runTest {
        val vm = crear()
        vm.segundoPlano()
        llenar(vm, formReserva)
        vm.captura(true)
        vm.segundoPlano(); advanceUntilIdle()
        verify(exactly = 0) { avisos.publicar(any(), any(), any(), any()) }
        vm.captura(false)
        vm.segundoPlano(); advanceUntilIdle()
        verify { avisos.publicar(101, any(), any(), "BORRADORES") }
        assertNotNull(vm.pantalla.value.formulario)
    }

    @Test fun descartarCierraFormularioDelMismoTipo() = runTest {
        val vm = crear()
        llenar(vm, formMovimiento)
        vm.descartar("RESERVA"); advanceUntilIdle()
        assertNotNull(vm.pantalla.value.formulario)
        vm.descartar("FINANZAS"); advanceUntilIdle()
        assertNull(vm.pantalla.value.formulario)
        coVerify { repo.descartar("RESERVA"); repo.descartar("FINANZAS") }
    }

    @Test fun cancelarReserva() = runTest {
        val vm = crear()
        vm.cancelar(reserva); advanceUntilIdle()
        coVerify { repo.cambiarEstado(reserva, Estados.CANCELADA) }
        assertEquals("Reserva cancelada. El horario queda disponible.", vm.pantalla.value.mensaje)
        vm.mensajeConsumido()
        assertNull(vm.pantalla.value.mensaje)
    }

    @Test fun directivaApruebaYRechaza() = runTest {
        val vm = crear()
        vm.aprobar(reserva); advanceUntilIdle()
        assertEquals("Reserva aprobada.", vm.pantalla.value.mensaje)
        vm.rechazar(reserva); advanceUntilIdle()
        assertEquals("Reserva rechazada.", vm.pantalla.value.mensaje)
        coVerify { repo.cambiarEstado(reserva, Estados.APROBADA); repo.cambiarEstado(reserva, Estados.RECHAZADA) }
    }

    @Test fun avisaAlVecinoCuandoSuReservaCambiaDeEstado() = runTest {
        SesionActual.usuarioId = 1
        coEvery { repo.sincronizar() } returns listOf(
            reserva.copy(estado = Estados.APROBADA, usuarioId = 1),
            reserva.copy(id = 8, estado = Estados.RECHAZADA, usuarioId = 99))
        val vm = crear()
        vm.sincronizar(); advanceUntilIdle()
        verify { avisos.publicar(207, "Tu reserva fue aprobada", any(), "RESERVAS") }
        verify(exactly = 0) { avisos.publicar(208, any(), any(), any()) }
        SesionActual.usuarioId = null
    }

    @Test fun eliminarReservaYMovimiento() = runTest {
        val vm = crear()
        vm.eliminarReserva(7); advanceUntilIdle()
        assertEquals("Reserva eliminada.", vm.pantalla.value.mensaje)
        vm.eliminarMovimiento(3); advanceUntilIdle()
        assertEquals("Movimiento eliminado.", vm.pantalla.value.mensaje)
        coVerify { repo.eliminarReserva(7); repo.eliminarMovimiento(3) }
    }

    @Test fun errorInesperadoMuestraMensajeGenerico() = runTest {
        coEvery { repo.eliminarReserva(any()) } throws IllegalStateException("500")
        val vm = crear()
        vm.eliminarReserva(7); advanceUntilIdle()
        assertEquals("No se pudo completar la operación. Revisa los datos o inténtalo nuevamente.", vm.pantalla.value.error)
        assertFalse(vm.pantalla.value.ocupado)
    }

    @Test fun fotoSeAgregaAlFormulario() = runTest {
        val vm = crear()
        vm.abrir("RESERVA"); advanceUntilIdle()
        vm.captura(true)
        assertTrue(vm.pantalla.value.capturando)
        vm.foto("content://foto")
        assertFalse(vm.pantalla.value.capturando)
        assertEquals("content://foto", vm.pantalla.value.formulario?.foto)
    }
}
