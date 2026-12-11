package com.example.JuegaPartidos.data

import com.example.JuegaPartidos.data.model.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val code: Int?,
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: HttpException) {
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
    val error = runCatching { Gson().fromJson(body, ApiErrorResponse::class.java) }.getOrNull()
    ApiResult.Error(
        code = e.code(),
        message = error?.mensaje ?: error?.message ?: "Error del servidor (${e.code()})",
        fieldErrors = error?.errors.orEmpty().mapValues { it.value.firstOrNull().orEmpty() },
    )
} catch (_: IOException) {
    ApiResult.Error(null, "Sin conexión con el servidor")
}
