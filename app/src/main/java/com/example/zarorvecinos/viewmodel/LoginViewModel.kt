package com.example.zarorvecinos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zarorvecinos.model.CredencialesInvalidas
import com.example.zarorvecinos.model.Usuario
import com.example.zarorvecinos.network.SesionActual
import com.example.zarorvecinos.repository.AuthRepository
import com.example.zarorvecinos.validation.Validacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class Sesion(
    val email: String = "", val password: String = "",
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false, val error: String? = null,
    val usuario: Usuario? = null
)

class LoginViewModel(private val repo: AuthRepository = AuthRepository()) : ViewModel() {
    private val _sesion = MutableStateFlow(Sesion())
    val sesion = _sesion.asStateFlow()

    fun cambiarEmail(valor: String) = _sesion.update { it.copy(email = valor, errores = it.errores - "email", error = null) }
    fun cambiarPassword(valor: String) = _sesion.update { it.copy(password = valor, errores = it.errores - "password", error = null) }

    fun iniciarSesion() {
        val s = _sesion.value
        if (s.cargando) return
        val errores = Validacion.erroresLogin(s.email, s.password)
        if (errores.isNotEmpty()) { _sesion.update { it.copy(errores = errores) }; return }
        _sesion.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val usuario = repo.login(s.email, s.password)
                SesionActual.usuarioId = usuario.id
                _sesion.value = Sesion(usuario = usuario)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _sesion.update { it.copy(cargando = false, error = when (e) {
                    is CredencialesInvalidas -> e.message
                    is IOException -> "No se pudo conectar con el servidor. Verifica que el backend esté en ejecución."
                    else -> "No se pudo iniciar sesión. Inténtalo nuevamente."
                }) }
            }
        }
    }

    fun cerrarSesion() {
        SesionActual.usuarioId = null
        _sesion.value = Sesion()
    }
}
