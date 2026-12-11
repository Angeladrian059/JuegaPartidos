package com.example.JuegaPartidos.data.remote

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String,
)

data class TorneoRequest(
    val nombre: String,
    val sede: String,
    val premio: String,
)

data class EquipoRequest(
    val idTorneo: Int?,
    val nombre: String,
    val ciudad: String,
    val entrenador: String,
    val fechaFundacion: String,
)

data class PartidoRequest(
    val fecha: String,
    val estadio: String,
    val jornada: Int?,
    val idLocal: Int?,
    val idVisitante: Int?,
    val golesLocal: Int,
    val golesVisitante: Int,
)
