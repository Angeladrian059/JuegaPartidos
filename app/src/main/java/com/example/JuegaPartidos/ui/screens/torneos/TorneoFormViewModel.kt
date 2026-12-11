package com.example.JuegaPartidos.ui.screens.torneos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.remote.TorneoRequest
import com.example.JuegaPartidos.data.repository.TorneoRepository
import com.example.JuegaPartidos.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TorneoFormState(
    val nombre: String = "",
    val sede: String = "",
    val premio: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val guardado: Boolean = false,
)

class TorneoFormViewModel(private val id: Int?, private val repo: TorneoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(TorneoFormState())
    val estado = _estado.asStateFlow()

    init {
        if (id != null) viewModelScope.launch {
            when (val r = repo.detalle(id)) {
                is ApiResult.Success -> _estado.update {
                    it.copy(nombre = r.data.nombre, sede = r.data.sede.orEmpty(), premio = r.data.premio.orEmpty())
                }
                is ApiResult.Error -> _estado.update { it.copy(error = r.message) }
            }
        }
    }

    fun cambiar(nuevo: TorneoFormState) {
        _estado.value = nuevo.copy(error = null, errores = emptyMap())
    }

    fun guardar() {
        val s = _estado.value
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val body = TorneoRequest(s.nombre.trim(), s.sede.trim(), s.premio.trim())
            val r = if (id == null) repo.crear(body) else repo.actualizar(id, body)
            _estado.update {
                when (r) {
                    is ApiResult.Success -> it.copy(cargando = false, guardado = true)
                    is ApiResult.Error -> it.copy(
                        cargando = false,
                        error = if (r.fieldErrors.isEmpty()) r.message else null,
                        errores = r.fieldErrors,
                    )
                }
            }
        }
    }

    companion object {
        fun factory(id: Int?) = viewModelFactory { initializer { TorneoFormViewModel(id, appContainer.torneoRepository) } }
    }
}
