package com.example.JuegaPartidos.data.remote

import com.example.JuegaPartidos.data.model.AuthResponse
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.data.model.Mensaje
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.data.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TorneoApi {

    @POST("register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("logout") suspend fun logout(): Mensaje
    @GET("me") suspend fun me(): Usuario

    @GET("torneos") suspend fun getTorneos(): List<Torneo>
    @GET("torneos/{id}") suspend fun getTorneo(@Path("id") id: Int): Torneo
    @POST("torneos") suspend fun crearTorneo(@Body body: TorneoRequest): Torneo
    @PATCH("torneos/{id}") suspend fun actualizarTorneo(@Path("id") id: Int, @Body body: TorneoRequest): Torneo
    @DELETE("torneos/{id}") suspend fun eliminarTorneo(@Path("id") id: Int): Mensaje

    @GET("equipos") suspend fun getEquipos(): List<Equipo>
    @GET("equipos/{id}") suspend fun getEquipo(@Path("id") id: Int): Equipo
    @POST("equipos") suspend fun crearEquipo(@Body body: EquipoRequest): Equipo
    @PATCH("equipos/{id}") suspend fun actualizarEquipo(@Path("id") id: Int, @Body body: EquipoRequest): Equipo
    @DELETE("equipos/{id}") suspend fun eliminarEquipo(@Path("id") id: Int): Mensaje

    @GET("partidos") suspend fun getPartidos(): List<Partido>
    @GET("partidos/{id}") suspend fun getPartido(@Path("id") id: Int): Partido
    @POST("partidos") suspend fun crearPartido(@Body body: PartidoRequest): Partido
    @PATCH("partidos/{id}") suspend fun actualizarPartido(@Path("id") id: Int, @Body body: PartidoRequest): Partido
    @DELETE("partidos/{id}") suspend fun eliminarPartido(@Path("id") id: Int): Mensaje
}
