package com.example.JuegaPartidos.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.BotonGuardar
import com.example.JuegaPartidos.ui.components.CampoPassword
import com.example.JuegaPartidos.ui.components.CampoTexto

@Composable
fun LoginScreen(
    onEntrar: () -> Unit,
    onIrARegistro: () -> Unit,
    vm: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.listo) { if (s.listo) onEntrar() }

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(48.dp))
            Icon(Icons.Filled.SportsSoccer, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
            Text("TorneoFutbol", style = MaterialTheme.typography.headlineMedium)
            CampoTexto(s.email, { vm.cambiar(s.copy(email = it)) }, "Correo", s.errores["email"], KeyboardType.Email)
            CampoPassword("Contraseña", s.password, { vm.cambiar(s.copy(password = it)) }, s.errores["password"])
            BotonGuardar("Iniciar sesión", s.cargando, s.error, vm::entrar)
            TextButton(onClick = onIrARegistro) { Text("¿No tienes cuenta? Regístrate") }
        }
    }
}
