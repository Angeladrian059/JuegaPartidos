package com.example.JuegaPartidos.ui.screens.torneos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.TorneoRepository
import com.example.JuegaPartidos.di.appContainer
import com.example.JuegaPartidos.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

class TorneosViewModel(private val repo: TorneoRepository, equipoRepo: EquipoRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Torneo>>>(UiState.Loading)
    val estado = _estado.asStateFlow()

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

    companion object {
        val Factory = viewModelFactory {
            initializer { TorneosViewModel(appContainer.torneoRepository, appContainer.equipoRepository) }
        }
    }
}
