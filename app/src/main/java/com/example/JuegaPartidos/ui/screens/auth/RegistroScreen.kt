package com.example.JuegaPartidos.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.BotonGuardar
import com.example.JuegaPartidos.ui.components.CampoPassword
import com.example.JuegaPartidos.ui.components.CampoTexto
import com.example.JuegaPartidos.ui.components.PantallaForm

@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    onRegistrado: () -> Unit,
    vm: RegistroViewModel = viewModel(factory = RegistroViewModel.Factory),
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.listo) { if (s.listo) onRegistrado() }

    PantallaForm("Crear cuenta", onVolver) {
        CampoTexto(s.nombre, { vm.cambiar(s.copy(nombre = it)) }, "Nombre", s.errores["name"])
        CampoTexto(s.email, { vm.cambiar(s.copy(email = it)) }, "Correo", s.errores["email"], KeyboardType.Email)
        CampoPassword("Contraseña", s.password, { vm.cambiar(s.copy(password = it)) }, s.errores["password"])
        CampoPassword("Confirmar contraseña", s.confirmacion, { vm.cambiar(s.copy(confirmacion = it)) })
        BotonGuardar("Registrarme", s.cargando, s.error, vm::registrar)
    }
}
