package com.example.JuegaPartidos.data.model

data class Torneo(
    val idTorneo: Int = 0,
    val nombre: String = "",
    val sede: String? = null,
    val premio: String? = null,
    val userId: Int = 0,
    val esMio: Boolean = false,
    val user: Usuario? = null,
    val equipos: List<Equipo> = emptyList(),
    val partidos: List<Partido> = emptyList(),
)

data class Equipo(
    val idEquipo: Int = 0,
    val idTorneo: Int? = null,
    val nombre: String = "",
    val ciudad: String? = null,
    val entrenador: String? = null,
    val fechaFundacion: String? = null,
    val torneo: Torneo? = null,
)

data class Partido(
    val idPartido: Int = 0,
    val fecha: String = "",
    val estadio: String? = null,
    val jornada: Int? = null,
    val idLocal: Int = 0,
    val idVisitante: Int = 0,
    val golesLocal: Int = 0,
    val golesVisitante: Int = 0,
    val equipoLocal: Equipo? = null,
    val equipoVisitante: Equipo? = null,
)

data class Usuario(val id: Int = 0, val name: String = "", val email: String = "", val createdAt: String? = null)
data class AuthResponse(val usuario: Usuario, val token: String)
data class Mensaje(val mensaje: String? = null)
data class ApiErrorResponse(
    val message: String? = null,
    val mensaje: String? = null,
    val errors: Map<String, List<String>>? = null,
)
