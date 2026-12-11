package com.example.JuegaPartidos.ui.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.JuegaPartidos.data.model.Jugador
import com.example.JuegaPartidos.data.remote.RetrofitClient
import com.example.JuegaPartidos.data.remote.mensajeDeError

import kotlinx.coroutines.launch

class JugadoresViewModel : ViewModel() {

    private val api = RetrofitClient.api

    var jugadores by mutableStateOf<List<Jugador>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                jugadores = api.getJugadores()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
            cargando = false
        }
    }

    // id 0 = nuevo (POST); otro id = editar (PUT)
    fun guardar(jugador: Jugador, alTerminar: () -> Unit) {
        viewModelScope.launch {
            try {
                if (jugador.idJugador == 0) api.crearJugador(jugador)
                else api.actualizarJugador(jugador.idJugador, jugador)
                mensaje = "Jugador guardado"
                cargar()
                alTerminar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun eliminar(jugador: Jugador) {
        viewModelScope.launch {
            try {
                api.eliminarJugador(jugador.idJugador)
                mensaje = "Jugador eliminado"
                cargar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun buscar(id: Int): Jugador? = jugadores.find { it.idJugador == id }

    fun mensajeMostrado() {
        mensaje = null
    }
}
