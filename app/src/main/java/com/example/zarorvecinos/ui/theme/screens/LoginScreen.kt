package com.example.zarorvecinos.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.zarorvecinos.viewmodel.Sesion

@Composable
fun LoginScreen(s: Sesion, onEmail: (String) -> Unit, onPassword: (String) -> Unit, onIngresar: () -> Unit) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Zaror Vecinos", style = MaterialTheme.typography.headlineMedium)
            Text("Inicia sesión para gestionar reservas y finanzas de la junta de vecinos.")
            OutlinedTextField(value = s.email, onValueChange = onEmail, enabled = !s.cargando,
                label = { Text("Correo") }, singleLine = true, isError = s.errores["email"] != null,
                supportingText = { s.errores["email"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = s.password, onValueChange = onPassword, enabled = !s.cargando,
                label = { Text("Contraseña") }, singleLine = true, isError = s.errores["password"] != null,
                supportingText = { s.errores["password"]?.let { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onIngresar() }),
                modifier = Modifier.fillMaxWidth())
            s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = onIngresar, enabled = !s.cargando, modifier = Modifier.fillMaxWidth()) {
                Text(if (s.cargando) "Ingresando..." else "Ingresar")
            }
        }
    }
}
