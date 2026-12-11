package com.example.JuegaPartidos.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.JuegaPartidos.data.local.SesionManager
import com.example.JuegaPartidos.data.model.AuthResponse
import com.example.JuegaPartidos.data.model.LoginRequest
import com.example.JuegaPartidos.data.model.RegisterRequest
import com.example.JuegaPartidos.data.remote.RetrofitClient
import com.example.JuegaPartidos.data.remote.mensajeDeError
import kotlinx.coroutines.launch


// AndroidViewModel porque necesita el Context para DataStore
class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val sesion = SesionManager(app)
    private val api = RetrofitClient.api

    // null = todavía leyendo el teléfono; true/false = hay o no sesión
    var haySesion by mutableStateOf<Boolean?>(null)
        private set
    var nombreUsuario by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        // Cada vez que cambia el token guardado, se actualiza Retrofit y la pantalla
        viewModelScope.launch {
            sesion.token.collect { t ->
                RetrofitClient.token = t
                haySesion = t != null
            }
        }
        viewModelScope.launch {
            sesion.nombre.collect { nombreUsuario = it ?: "" }
        }
        // Token vencido o borrado en el servidor: cerrar sesión local
        RetrofitClient.alNoAutorizado = {
            viewModelScope.launch { sesion.borrar() }
        }
    }

    fun login(email: String, password: String) {
        enviar { api.login(LoginRequest(email.trim(), password)) }
    }

    fun registrar(nombre: String, email: String, password: String, confirmacion: String) {
        enviar { api.register(RegisterRequest(nombre.trim(), email.trim(), password, confirmacion)) }
    }

    private fun enviar(peticion: suspend () -> AuthResponse) {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val r = peticion()
                sesion.guardar(r.token, r.usuario.name)   // esto cambia haySesion a true
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
            cargando = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                api.logout()          // borra el token en Laravel
            } catch (e: Exception) {
                // aunque falle (sin internet), cerramos la sesión en el teléfono
            }
            sesion.borrar()           // esto cambia haySesion a false
        }
    }

    fun errorMostrado() {
        error = null
    }
}
