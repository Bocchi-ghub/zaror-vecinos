package com.example.zarorvecinos.model

data class Usuario(val id: Int, val nombre: String, val email: String, val rol: String)

/** Perfiles del MVP. */
object Roles {
    const val VECINO = "VECINO"
    const val DIRECTIVA = "DIRECTIVA"
    const val TESORERIA = "TESORERIA"
    fun etiqueta(rol: String) = when (rol) { VECINO -> "Vecino/a"; DIRECTIVA -> "Directiva"; TESORERIA -> "Tesorería"; else -> rol }
}

data class LoginRequest(val email: String, val password: String)

class CredencialesInvalidas : Exception("Correo o contraseña incorrectos.")
