package com.example.zarorvecinos.repository

import com.example.zarorvecinos.model.CredencialesInvalidas
import com.example.zarorvecinos.model.LoginRequest
import com.example.zarorvecinos.model.Usuario
import com.example.zarorvecinos.network.BackendApiService
import com.example.zarorvecinos.network.BackendRetrofitClient
import retrofit2.HttpException

class AuthRepository(private val api: BackendApiService = BackendRetrofitClient.api) {
    suspend fun login(email: String, password: String): Usuario {
        val respuesta = api.login(LoginRequest(email.trim(), password))
        if (respuesta.code() == 401) throw CredencialesInvalidas()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return requireNotNull(respuesta.body())
    }
}
