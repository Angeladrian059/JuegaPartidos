package com.example.JuegaPartidos.ui.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.data.remote.RetrofitClient
import com.example.JuegaPartidos.data.remote.mensajeDeError

import kotlinx.coroutines.launch

class EquiposViewModel : ViewModel() {

    private val api = RetrofitClient.api

    var equipos by mutableStateOf<List<Equipo>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                equipos = api.getEquipos()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
            cargando = false
        }
    }

    // id 0 = nuevo (POST); otro id = editar (PUT)
    fun guardar(equipo: Equipo, alTerminar: () -> Unit) {
        viewModelScope.launch {
            try {
                if (equipo.idEquipo == 0) api.crearEquipo(equipo)
                else api.actualizarEquipo(equipo.idEquipo, equipo)
                mensaje = "Equipo guardado"
                cargar()
                alTerminar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun eliminar(equipo: Equipo) {
        viewModelScope.launch {
            try {
                api.eliminarEquipo(equipo.idEquipo)
                mensaje = "Equipo eliminado"
                cargar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun buscar(id: Int): Equipo? = equipos.find { it.idEquipo == id }

    fun mensajeMostrado() {
        mensaje = null
    }
}
