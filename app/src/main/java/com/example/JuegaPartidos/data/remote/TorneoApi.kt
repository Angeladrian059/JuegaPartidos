package com.example.JuegaPartidos.data.remote

import com.example.JuegaPartidos.data.model.AuthResponse
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.data.model.Jugador
import com.example.JuegaPartidos.data.model.LoginRequest
import com.example.JuegaPartidos.data.model.Mensaje
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.data.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TorneoApi {

    // ---------- Sesión (login y register no necesitan token) ----------
    @POST("register")
    suspend fun register(@Body datos: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body datos: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): Mensaje

    // ---------- Equipos ----------
    @GET("equipos")
    suspend fun getEquipos(): List<Equipo>

    @POST("equipos")
    suspend fun crearEquipo(@Body equipo: Equipo): Equipo

    @PUT("equipos/{id}")
    suspend fun actualizarEquipo(@Path("id") id: Int, @Body equipo: Equipo): Equipo

    @DELETE("equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Int): Mensaje

    // ---------- Jugadores ----------
    @GET("jugadores")
    suspend fun getJugadores(): List<Jugador>

    @POST("jugadores")
    suspend fun crearJugador(@Body jugador: Jugador): Jugador

    @PUT("jugadores/{id}")
    suspend fun actualizarJugador(@Path("id") id: Int, @Body jugador: Jugador): Jugador

    @DELETE("jugadores/{id}")
    suspend fun eliminarJugador(@Path("id") id: Int): Mensaje

    // ---------- Partidos ----------
    @GET("partidos")
    suspend fun getPartidos(): List<Partido>

    @POST("partidos")
    suspend fun crearPartido(@Body partido: Partido): Partido

    @PUT("partidos/{id}")
    suspend fun actualizarPartido(@Path("id") id: Int, @Body partido: Partido): Partido

    @DELETE("partidos/{id}")
    suspend fun eliminarPartido(@Path("id") id: Int): Mensaje
}