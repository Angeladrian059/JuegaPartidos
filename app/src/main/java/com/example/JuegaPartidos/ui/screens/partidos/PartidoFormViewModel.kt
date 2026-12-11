package com.example.JuegaPartidos.ui.screens.partidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.data.remote.PartidoRequest
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.PartidoRepository
import com.example.JuegaPartidos.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PartidoFormState(
    val fecha: String = "",
    val estadio: String = "",
    val jornada: String = "",
    val idLocal: Int? = null,
    val idVisitante: Int? = null,
    val golesLocal: String = "0",
    val golesVisitante: String = "0",
    val equipos: List<Equipo> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val guardado: Boolean = false,
)

class PartidoFormViewModel(
    private val id: Int?,
    private val repo: PartidoRepository,
    equipoRepo: EquipoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow(PartidoFormState())
    val estado = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val r = equipoRepo.lista()
            if (r is ApiResult.Success) _estado.update { it.copy(equipos = r.data) }
        }
        if (id != null) viewModelScope.launch {
            when (val r = repo.detalle(id)) {
                is ApiResult.Success -> _estado.update {
                    it.copy(
                        fecha = r.data.fecha,
                        estadio = r.data.estadio.orEmpty(),
                        jornada = r.data.jornada?.toString().orEmpty(),
                        idLocal = r.data.idLocal,
                        idVisitante = r.data.idVisitante,
                        golesLocal = r.data.golesLocal.toString(),
                        golesVisitante = r.data.golesVisitante.toString(),
                    )
                }
                is ApiResult.Error -> _estado.update { it.copy(error = r.message) }
            }
        }
    }

    fun cambiar(nuevo: PartidoFormState) {
        _estado.value = nuevo.copy(error = null, errores = emptyMap())
    }

    fun guardar() {
        val s = _estado.value
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val body = PartidoRequest(
                fecha = s.fecha.trim(),
                estadio = s.estadio.trim(),
                jornada = s.jornada.toIntOrNull(),
                idLocal = s.idLocal,
                idVisitante = s.idVisitante,
                golesLocal = s.golesLocal.toIntOrNull() ?: 0,
                golesVisitante = s.golesVisitante.toIntOrNull() ?: 0,
            )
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
            initializer { PartidoFormViewModel(id, appContainer.partidoRepository, appContainer.equipoRepository) }
        }
    }
}
