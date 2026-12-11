package com.example.JuegaPartidos.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.JuegaPartidos.ui.screens.EquipoFormScreen
import com.example.JuegaPartidos.ui.screens.EquiposScreen
import com.example.JuegaPartidos.ui.screens.JugadorFormScreen
import com.example.JuegaPartidos.ui.screens.JugadoresScreen
import com.example.JuegaPartidos.ui.screens.LoginScreen
import com.example.JuegaPartidos.ui.screens.PartidoFormScreen
import com.example.JuegaPartidos.ui.screens.PartidosScreen
import com.example.JuegaPartidos.ui.screens.RegistroScreen
import com.example.JuegaPartidos.ui.viewmodel.AuthViewModel
import com.example.JuegaPartidos.ui.viewmodel.EquiposViewModel
import com.example.JuegaPartidos.ui.viewmodel.JugadoresViewModel
import com.example.JuegaPartidos.ui.viewmodel.PartidosViewModel

private data class Pestana(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

private val pestanas = listOf(
    Pestana("equipos", "Equipos", Icons.Filled.Groups),
    Pestana("jugadores", "Jugadores", Icons.Filled.Person),
    Pestana("partidos", "Partidos", Icons.Filled.SportsSoccer)
)

@Composable
fun TorneoApp() {
    val authVm: AuthViewModel = viewModel()
    val haySesion = authVm.haySesion

    if (haySesion == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    key(haySesion) {
        val nav = rememberNavController()

        NavHost(
            navController = nav,
            startDestination = if (haySesion) "torneo" else "login"
        ) {
            if (haySesion) {
                composable("torneo") {
                    NavegacionPrincipal(onSalir = authVm::logout)
                }
            } else {
                composable("login") {
                    LoginScreen(
                        vm = authVm,
                        onIrARegistro = {
                            nav.navigate("registro") {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("registro") {
                    RegistroScreen(
                        vm = authVm,
                        onVolver = { nav.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavegacionPrincipal(onSalir: () -> Unit) {
    val nav = rememberNavController()

    val equiposVm: EquiposViewModel = viewModel()
    val jugadoresVm: JugadoresViewModel = viewModel()
    val partidosVm: PartidosViewModel = viewModel()

    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    Scaffold(
        bottomBar = {
            if (pestanas.any { it.ruta == rutaActual }) {
                NavigationBar {
                    pestanas.forEach { pestana ->
                        NavigationBarItem(
                            selected = rutaActual == pestana.ruta,
                            onClick = {
                                if (rutaActual != pestana.ruta) {
                                    nav.navigate(pestana.ruta) {
                                        popUpTo(nav.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = pestana.icono,
                                    contentDescription = null
                                )
                            },
                            label = { Text(pestana.titulo) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "equipos",
            modifier = Modifier.padding(padding)
        ) {
            val argumentoId = listOf(
                navArgument("id") { type = NavType.IntType }
            )

            composable("equipos") {
                EquiposScreen(
                    vm = equiposVm,
                    onNuevo = { nav.navigate("equipo_form/0") },
                    onEditar = { id -> nav.navigate("equipo_form/$id") },
                    onSalir = onSalir
                )
            }

            composable("equipo_form/{id}", arguments = argumentoId) { destino ->
                EquipoFormScreen(
                    vm = equiposVm,
                    id = destino.arguments?.getInt("id") ?: 0,
                    onVolver = { nav.popBackStack() }
                )
            }

            composable("jugadores") {
                JugadoresScreen(
                    vm = jugadoresVm,
                    onNuevo = { nav.navigate("jugador_form/0") },
                    onEditar = { id -> nav.navigate("jugador_form/$id") },
                    onSalir = onSalir
                )
            }

            composable("jugador_form/{id}", arguments = argumentoId) { destino ->
                JugadorFormScreen(
                    vm = jugadoresVm,
                    equiposVm = equiposVm,
                    id = destino.arguments?.getInt("id") ?: 0,
                    onVolver = { nav.popBackStack() }
                )
            }

            composable("partidos") {
                PartidosScreen(
                    vm = partidosVm,
                    onNuevo = { nav.navigate("partido_form/0") },
                    onEditar = { id -> nav.navigate("partido_form/$id") },
                    onSalir = onSalir
                )
            }

            composable("partido_form/{id}", arguments = argumentoId) { destino ->
                PartidoFormScreen(
                    vm = partidosVm,
                    equiposVm = equiposVm,
                    id = destino.arguments?.getInt("id") ?: 0,
                    onVolver = { nav.popBackStack() }
                )
            }
        }
    }
}