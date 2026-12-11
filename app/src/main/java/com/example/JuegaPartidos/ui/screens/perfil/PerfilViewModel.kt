package com.example.JuegaPartidos.ui.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.data.model.Usuario
import com.example.JuegaPartidos.data.repository.AuthRepository
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.TorneoRepository
import com.example.JuegaPartidos.di.appContainer
import com.example.JuegaPartidos.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

data class Perfil(val usuario: Usuario, val torneos: List<Torneo>)

class PerfilViewModel(
    private val authRepo: AuthRepository,
    private val torneoRepo: TorneoRepository,
    equipoRepo: EquipoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Perfil>>(UiState.Loading)
    val estado = _estado.asStateFlow()

    init {
        cargar()
        viewModelScope.launch { merge(torneoRepo.cambios, equipoRepo.cambios).collect { cargar() } }
    }

    fun cargar() {
        viewModelScope.launch {
            val usuario = authRepo.perfil()
            val torneos = torneoRepo.lista()
            _estado.value = when {
                usuario is ApiResult.Error -> UiState.Error(usuario.message)
                torneos is ApiResult.Error -> UiState.Error(torneos.message)
                usuario is ApiResult.Success && torneos is ApiResult.Success ->
                    UiState.Success(Perfil(usuario.data, torneos.data.filter { it.esMio }))
                else -> UiState.Error("Error al cargar el perfil")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { PerfilViewModel(appContainer.authRepository, appContainer.torneoRepository, appContainer.equipoRepository) }
        }
    }
}
