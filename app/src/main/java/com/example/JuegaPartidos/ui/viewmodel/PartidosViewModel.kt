package com.example.JuegaPartidos.ui.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.data.remote.RetrofitClient
import com.example.JuegaPartidos.data.remote.mensajeDeError
class PartidosViewModel : ViewModel() {

    private val api = RetrofitClient.api

    var partidos by mutableStateOf<List<Partido>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                partidos = api.getPartidos()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
            cargando = false
        }
    }

    // id 0 = nuevo (POST); otro id = editar (PUT)
    fun guardar(partido: Partido, alTerminar: () -> Unit) {
        viewModelScope.launch {
            try {
                if (partido.idPartido == 0) api.crearPartido(partido)
                else api.actualizarPartido(partido.idPartido, partido)
                mensaje = "Partido guardado"
                cargar()
                alTerminar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun eliminar(partido: Partido) {
        viewModelScope.launch {
            try {
                api.eliminarPartido(partido.idPartido)
                mensaje = "Partido eliminado"
                cargar()
            } catch (e: Exception) {
                mensaje = mensajeDeError(e)
            }
        }
    }

    fun buscar(id: Int): Partido? = partidos.find { it.idPartido == id }

    fun mensajeMostrado() {
        mensaje = null
    }
}
