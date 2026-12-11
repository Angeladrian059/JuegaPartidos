package com.example.JuegaPartidos.data.repository

import com.example.JuegaPartidos.data.ApiResult
import com.example.JuegaPartidos.data.remote.PartidoRequest
import com.example.JuegaPartidos.data.remote.TorneoApi
import com.example.JuegaPartidos.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class PartidoRepository(private val api: TorneoApi) {

    private val _cambios = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cambios = _cambios.asSharedFlow()

    suspend fun lista() = safeApiCall { api.getPartidos() }
    suspend fun detalle(id: Int) = safeApiCall { api.getPartido(id) }
    suspend fun crear(body: PartidoRequest) = avisar(safeApiCall { api.crearPartido(body) })
    suspend fun actualizar(id: Int, body: PartidoRequest) = avisar(safeApiCall { api.actualizarPartido(id, body) })
    suspend fun eliminar(id: Int) = avisar(safeApiCall { api.eliminarPartido(id) })

    private fun <T> avisar(result: ApiResult<T>): ApiResult<T> {
        if (result is ApiResult.Success) _cambios.tryEmit(Unit)
        return result
    }
}
