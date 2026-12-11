package com.example.JuegaPartidos.data.remote


import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.HttpException
import java.io.IOException

// Convierte cualquier error en un texto para mostrar al usuario
fun mensajeDeError(e: Throwable): String = when (e) {
    is HttpException -> {
        // Laravel manda {"message": ...} (422) o {"mensaje": ...} (404, 409)
        val texto = try {
            val json = Gson().fromJson(e.response()?.errorBody()?.string(), JsonObject::class.java)
            json.get("mensaje")?.asString ?: json.get("message")?.asString
        } catch (ex: Exception) {
            null
        }
        texto ?: "Error ${e.code()} del servidor"
    }
    is IOException -> "No hay conexión con el servidor. ¿Está corriendo php artisan serve?"
    else -> e.message ?: "Error desconocido"
}
