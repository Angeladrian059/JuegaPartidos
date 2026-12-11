package com.example.JuegaPartidos.ui.screens.torneos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.PartidoRepository
import com.example.JuegaPartidos.data.repository.TorneoRepository
import com.example.JuegaPartidos.di.appContainer
import com.example.JuegaPartidos.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

class TorneoDetalleViewModel(
    private val id: Int,
    private val repo: TorneoRepository,
    equipoRepo: EquipoRepository,
    partidoRepo: PartidoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Torneo>>(UiState.Loading)
    val estado = _estado.asStateFlow()
    val mensajes = MutableSharedFlow<String>()
    val eliminado = MutableStateFlow(false)

    init {
        cargar()
        viewModelScope.launch { merge(repo.cambios, equipoRepo.cambios, partidoRepo.cambios).collect { cargar() } }
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = when (val r = repo.detalle(id)) {
                is ApiResult.Success -> UiState.Success(r.data)
                is ApiResult.Error -> UiState.Error(r.message)
            }
        }
    }

    fun eliminar() {
        viewModelScope.launch {
            when (val r = repo.eliminar(id)) {
                is ApiResult.Success -> eliminado.value = true
                is ApiResult.Error -> mensajes.emit(r.message)
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                TorneoDetalleViewModel(id, appContainer.torneoRepository, appContainer.equipoRepository, appContainer.partidoRepository)
            }
        }
    }
}
