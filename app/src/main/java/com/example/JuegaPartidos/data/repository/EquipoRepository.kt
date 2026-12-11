package com.example.JuegaPartidos.data.repository

import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.remote.EquipoRequest
import com.example.JuegaPartidos.data.remote.TorneoApi
import com.example.JuegaPartidos.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class EquipoRepository(private val api: TorneoApi) {

    private val _cambios = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cambios = _cambios.asSharedFlow()

    suspend fun lista() = safeApiCall { api.getEquipos() }
    suspend fun detalle(id: Int) = safeApiCall { api.getEquipo(id) }
    suspend fun crear(body: EquipoRequest) = avisar(safeApiCall { api.crearEquipo(body) })
    suspend fun actualizar(id: Int, body: EquipoRequest) = avisar(safeApiCall { api.actualizarEquipo(id, body) })
    suspend fun eliminar(id: Int) = avisar(safeApiCall { api.eliminarEquipo(id) })

    private fun <T> avisar(result: ApiResult<T>): ApiResult<T> {
        if (result is ApiResult.Success) _cambios.tryEmit(Unit)
        return result
    }
}
