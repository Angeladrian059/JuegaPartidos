package com.example.JuegaPartidos.data.repository

import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.local.SesionManager
import com.example.JuegaPartidos.data.model.AuthResponse
import com.example.JuegaPartidos.data.remote.LoginRequest
import com.example.JuegaPartidos.data.remote.RegisterRequest
import com.example.JuegaPartidos.data.remote.TorneoApi
import com.example.JuegaPartidos.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: TorneoApi, private val sesion: SesionManager) {

    val haySesion: Flow<Boolean> = sesion.token.map { !it.isNullOrBlank() }

    suspend fun login(email: String, password: String) =
        iniciar { api.login(LoginRequest(email, password)) }

    suspend fun registrar(request: RegisterRequest) =
        iniciar { api.register(request) }

    suspend fun perfil() = safeApiCall { api.me() }

    suspend fun logout() {
        safeApiCall { api.logout() }
        sesion.borrar()
    }

    private suspend fun iniciar(call: suspend () -> AuthResponse): ApiResult<AuthResponse> {
        val result = safeApiCall { call() }
        if (result is ApiResult.Success) sesion.guardar(result.data.token, result.data.usuario.name)
        return result
    }
}
