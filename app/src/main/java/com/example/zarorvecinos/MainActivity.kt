package com.example.zarorvecinos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zarorvecinos.ui.ZarorApp
import com.example.zarorvecinos.ui.theme.ZarorVecinosTheme
import com.example.zarorvecinos.ui.theme.screens.LoginScreen
import com.example.zarorvecinos.viewmodel.LoginViewModel
import com.example.zarorvecinos.viewmodel.ZarorViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue



class MainActivity : ComponentActivity() {
    private var solicitud by mutableStateOf<Pair<String, Long>?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        recibir(intent)
        setContent {
            val login: LoginViewModel = viewModel()
            val sesion by login.sesion.collectAsStateWithLifecycle()
            if (sesion.usuario == null) {
                ZarorVecinosTheme { LoginScreen(sesion, login::cambiarEmail, login::cambiarPassword, login::iniciarSesion) }
            } else {
                val vm: ZarorViewModel = viewModel()
                ZarorApp(vm, sesion.usuario!!, solicitud, onCerrarSesion = login::cerrarSesion)
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recibir(intent)
    }
    private fun recibir(intent: Intent?) {
        intent?.getStringExtra("destino")?.let { solicitud = it to System.nanoTime() }
        intent?.removeExtra("destino")
    }
}
