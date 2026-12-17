package com.example.zarorvecinos.viewmodel

import com.example.zarorvecinos.MainDispatcherRule
import com.example.zarorvecinos.model.CredencialesInvalidas
import com.example.zarorvecinos.model.Usuario
import com.example.zarorvecinos.network.SesionActual
import com.example.zarorvecinos.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<AuthRepository>()
    private val usuario = Usuario(1, "Directiva Zaror", "directiva@zaror.test", "DIRECTIVA")

    private fun conDatos() = LoginViewModel(repo).apply {
        cambiarEmail("directiva@zaror.test")
        cambiarPassword("zaror2026")
    }

    @Test fun camposInvalidosNoLlamanAlServidor() = runTest {
        val vm = LoginViewModel(repo)
        vm.iniciarSesion(); advanceUntilIdle()
        assertEquals(setOf("email", "password"), vm.sesion.value.errores.keys)
        coVerify(exactly = 0) { repo.login(any(), any()) }
        vm.cambiarEmail("a@b.cl")
        assertEquals(setOf("password"), vm.sesion.value.errores.keys)
    }

    @Test fun loginCorrectoGuardaUsuarioYBorraContrasena() = runTest {
        coEvery { repo.login("directiva@zaror.test", "zaror2026") } returns usuario
        val vm = conDatos()
        vm.iniciarSesion()
        assertTrue(vm.sesion.value.cargando)
        vm.iniciarSesion()
        advanceUntilIdle()
        coVerify(exactly = 1) { repo.login(any(), any()) }
        assertEquals(usuario, vm.sesion.value.usuario)
        assertEquals(1, SesionActual.usuarioId)
        assertEquals("", vm.sesion.value.password)
        assertFalse(vm.sesion.value.cargando)
    }

    @Test fun credencialesIncorrectasMuestranMensaje() = runTest {
        coEvery { repo.login(any(), any()) } throws CredencialesInvalidas()
        val vm = conDatos()
        vm.iniciarSesion(); advanceUntilIdle()
        assertEquals("Correo o contraseña incorrectos.", vm.sesion.value.error)
        assertNull(vm.sesion.value.usuario)
        assertFalse(vm.sesion.value.cargando)
    }

    @Test fun sinConexionMuestraMensaje() = runTest {
        coEvery { repo.login(any(), any()) } throws IOException("sin red")
        val vm = conDatos()
        vm.iniciarSesion(); advanceUntilIdle()
        assertTrue(vm.sesion.value.error!!.startsWith("No se pudo conectar con el servidor"))
    }

    @Test fun otroErrorMuestraMensajeGenerico() = runTest {
        coEvery { repo.login(any(), any()) } throws IllegalStateException("500")
        val vm = conDatos()
        vm.iniciarSesion(); advanceUntilIdle()
        assertEquals("No se pudo iniciar sesión. Inténtalo nuevamente.", vm.sesion.value.error)
    }

    @Test fun cerrarSesionVuelveAlEstadoInicial() = runTest {
        coEvery { repo.login(any(), any()) } returns usuario
        val vm = conDatos()
        vm.iniciarSesion(); advanceUntilIdle()
        vm.cerrarSesion()
        assertEquals(Sesion(), vm.sesion.value)
        assertNull(SesionActual.usuarioId)
    }
}
