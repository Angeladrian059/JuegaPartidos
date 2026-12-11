package com.example.JuegaPartidos.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Registro : NavKey
@Serializable data object Torneos : NavKey
@Serializable data class TorneoDetalle(val id: Int) : NavKey
@Serializable data class TorneoForm(val id: Int? = null) : NavKey
@Serializable data object Equipos : NavKey
@Serializable data class EquipoForm(val id: Int? = null) : NavKey
@Serializable data object Partidos : NavKey
@Serializable data class PartidoForm(val id: Int? = null) : NavKey
@Serializable data object Perfil : NavKey
