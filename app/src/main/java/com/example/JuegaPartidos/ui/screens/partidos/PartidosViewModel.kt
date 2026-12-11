package com.example.JuegaPartidos.ui.screens.partidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.PartidoRepository
import com.example.JuegaPartidos.di.appContainer
import com.example.JuegaPartidos.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

class PartidosViewModel(private val repo: PartidoRepository, equipoRepo: EquipoRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Partido>>>(UiState.Loading)
    val estado = _estado.asStateFlow()
    val mensajes = MutableSharedFlow<String>()

    init {
        cargar()
        viewModelScope.launch { merge(repo.cambios, equipoRepo.cambios).collect { cargar() } }
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = when (val r = repo.lista()) {
                is ApiResult.Success -> UiState.Success(r.data)
                is ApiResult.Error -> UiState.Error(r.message)
            }
        }
    }

    fun eliminar(p: Partido) {
        viewModelScope.launch {
            val r = repo.eliminar(p.idPartido)
            mensajes.emit(if (r is ApiResult.Error) r.message else "Partido eliminado")
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { PartidosViewModel(appContainer.partidoRepository, appContainer.equipoRepository) }
        }
    }
}
