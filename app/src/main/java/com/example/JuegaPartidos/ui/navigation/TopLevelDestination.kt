package com.example.JuegaPartidos.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class TopLevelDestination(val key: NavKey, val label: String, val icon: ImageVector) {
    TORNEOS(Torneos, "Torneos", Icons.Filled.EmojiEvents),
    EQUIPOS(Equipos, "Equipos", Icons.Filled.Groups),
    PARTIDOS(Partidos, "Partidos", Icons.Filled.SportsSoccer),
    PERFIL(Perfil, "Perfil", Icons.Filled.Person),
}
