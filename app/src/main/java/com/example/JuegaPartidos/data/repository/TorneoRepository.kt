package com.example.JuegaPartidos.data.repository

import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.remote.TorneoRequest
import com.example.JuegaPartidos.data.remote.TorneoApi
import com.example.JuegaPartidos.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class TorneoRepository(private val api: TorneoApi) {

    private val _cambios = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cambios = _cambios.asSharedFlow()

    suspend fun lista() = safeApiCall { api.getTorneos() }
    suspend fun detalle(id: Int) = safeApiCall { api.getTorneo(id) }
    suspend fun crear(body: TorneoRequest) = avisar(safeApiCall { api.crearTorneo(body) })
    suspend fun actualizar(id: Int, body: TorneoRequest) = avisar(safeApiCall { api.actualizarTorneo(id, body) })
    suspend fun eliminar(id: Int) = avisar(safeApiCall { api.eliminarTorneo(id) })

    private fun <T> avisar(result: ApiResult<T>): ApiResult<T> {
        if (result is ApiResult.Success) _cambios.tryEmit(Unit)
        return result
    }
}
