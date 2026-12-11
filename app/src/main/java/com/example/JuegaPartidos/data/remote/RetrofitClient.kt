package com.example.JuegaPartidos.data.remote


import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Emulador de Android Studio:
    private const val BASE_URL = "http://10.0.2.2:8000/api/"
    // Celular físico (cambia por la IP de tu PC y quita las //):
    // private const val BASE_URL = "http://192.168.1.50:8000/api/"

    // Token de la sesión actual. Lo pone AuthViewModel al iniciar sesión.
    @Volatile
    var token: String? = null

    // Se llama si el servidor responde 401 teniendo token (token inválido)
    var alNoAutorizado: (() -> Unit)? = null

    private val cliente = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val peticion = chain.request().newBuilder()
                .header("Accept", "application/json")
            token?.let { peticion.header("Authorization", "Bearer $it") }

            val respuesta = chain.proceed(peticion.build())
            if (respuesta.code() == 401 && token != null) { //ojo con esta linea...
                alNoAutorizado?.invoke()
            }
            respuesta
        }
        .build()

    // serializeNulls: si borras un campo opcional, se manda null y Laravel lo vacía
    private val gson = GsonBuilder().serializeNulls().create()

    val api: TorneoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(TorneoApi::class.java)
    }
}
