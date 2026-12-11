package com.example.JuegaPartidos.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.remote.RegisterRequest
import com.example.JuegaPartidos.data.repository.AuthRepository
import com.example.JuegaPartidos.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val listo: Boolean = false,
)

class RegistroViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroState())
    val estado = _estado.asStateFlow()

    fun cambiar(nuevo: RegistroState) {
        _estado.value = nuevo.copy(error = null, errores = emptyMap())
    }

    fun registrar() {
        val s = _estado.value
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val r = repo.registrar(RegisterRequest(s.nombre.trim(), s.email.trim(), s.password, s.confirmacion))
            _estado.update {
                when (r) {
                    is ApiResult.Success -> it.copy(cargando = false, listo = true)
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
        val Factory = viewModelFactory { initializer { RegistroViewModel(appContainer.authRepository) } }
    }
}
