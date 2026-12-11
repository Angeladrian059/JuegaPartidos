package com.example.JuegaPartidos.data.model


import com.google.gson.annotations.SerializedName

data class Equipo(
    @SerializedName("id_equipo") val idEquipo: Int = 0,
    val nombre: String = "",
    val ciudad: String? = null,
    val entrenador: String? = null,
    @SerializedName("fecha_fundacion") val fechaFundacion: String? = null
)

data class Jugador(
    @SerializedName("id_jugador") val idJugador: Int = 0,
    val nombre: String = "",
    val apellido: String = "",
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val posicion: String? = null,
    @SerializedName("numero_camiseta") val numeroCamiseta: Int? = null,
    val goles: Int = 0,
    @SerializedName("id_equipo") val idEquipo: Int = 0,
    val equipo: Equipo? = null          // llega en GET, se ignora al guardar
)

data class Partido(
    @SerializedName("id_partido") val idPartido: Int = 0,
    val fecha: String = "",
    val estadio: String? = null,
    val jornada: Int? = null,
    @SerializedName("id_local") val idLocal: Int = 0,
    @SerializedName("id_visitante") val idVisitante: Int = 0,
    @SerializedName("goles_local") val golesLocal: Int = 0,
    @SerializedName("goles_visitante") val golesVisitante: Int = 0,
    @SerializedName("equipo_local") val equipoLocal: Equipo? = null,
    @SerializedName("equipo_visitante") val equipoVisitante: Equipo? = null
)

data class Mensaje(val mensaje: String? = null)

// ---------- Login y registro ----------

data class Usuario(
    val id: Int = 0,
    val name: String = "",
    val email: String = ""
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

// Lo que responde Laravel en /login y /register
data class AuthResponse(
    val usuario: Usuario,
    val token: String
)
