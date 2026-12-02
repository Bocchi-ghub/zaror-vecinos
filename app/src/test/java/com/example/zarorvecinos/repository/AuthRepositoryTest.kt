package com.example.zarorvecinos.repository

import com.example.zarorvecinos.model.CredencialesInvalidas
import com.example.zarorvecinos.model.LoginRequest
import com.example.zarorvecinos.model.Usuario
import com.example.zarorvecinos.network.BackendApiService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryTest {
    private val api = mockk<BackendApiService>()
    private val repo = AuthRepository(api)
    private val usuario = Usuario(1, "Directiva Zaror", "directiva@zaror.test", "DIRECTIVA")

    @Test fun loginCorrectoDevuelveUsuarioYLimpiaEspacios() = runTest {
        coEvery { api.login(LoginRequest("directiva@zaror.test", "zaror2026")) } returns Response.success(usuario)
        assertEquals(usuario, repo.login("  directiva@zaror.test ", "zaror2026"))
    }

    @Test fun credencialesIncorrectas() = runTest {
        coEvery { api.login(any()) } returns Response.error(401, ResponseBody.create(null, ""))
        assertTrue(runCatching { repo.login("a@b.cl", "mala") }.exceptionOrNull() is CredencialesInvalidas)
    }

    @Test fun errorDelServidor() = runTest {
        coEvery { api.login(any()) } returns Response.error(500, ResponseBody.create(null, ""))
        val error = runCatching { repo.login("a@b.cl", "clave") }.exceptionOrNull()
        assertEquals(500, (error as HttpException).code())
    }
}
