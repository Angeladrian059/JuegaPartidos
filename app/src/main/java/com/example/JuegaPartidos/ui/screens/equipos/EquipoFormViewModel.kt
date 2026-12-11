package com.example.JuegaPartidos.ui.screens.equipos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.data.remote.EquipoRequest
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.TorneoRepository
import com.example.JuegaPartidos.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipoFormState(
    val idTorneo: Int? = null,
    val torneos: List<Torneo> = emptyList(),
    val nombre: String = "",
    val ciudad: String = "",
    val entrenador: String = "",
    val fechaFundacion: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val guardado: Boolean = false,
)

class EquipoFormViewModel(
    private val id: Int?,
    private val repo: EquipoRepository,
    torneoRepo: TorneoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow(EquipoFormState())
    val estado = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val r = torneoRepo.lista()
            if (r is ApiResult.Success) _estado.update { it.copy(torneos = r.data.filter { t -> t.esMio }) }
        }
        if (id != null) viewModelScope.launch {
            when (val r = repo.detalle(id)) {
                is ApiResult.Success -> _estado.update {
                    it.copy(
                        idTorneo = r.data.idTorneo,
                        nombre = r.data.nombre,
                        ciudad = r.data.ciudad.orEmpty(),
                        entrenador = r.data.entrenador.orEmpty(),
                        fechaFundacion = r.data.fechaFundacion.orEmpty(),
                    )
                }
                is ApiResult.Error -> _estado.update { it.copy(error = r.message) }
            }
        }
    }

    fun cambiar(nuevo: EquipoFormState) {
        _estado.value = nuevo.copy(error = null, errores = emptyMap())
    }

    fun guardar() {
        val s = _estado.value
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val body = EquipoRequest(s.idTorneo, s.nombre.trim(), s.ciudad.trim(), s.entrenador.trim(), s.fechaFundacion.trim())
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
        fun factory(id: Int?) = viewModelFactory {
            initializer { EquipoFormViewModel(id, appContainer.equipoRepository, appContainer.torneoRepository) }
        }
    }
}
