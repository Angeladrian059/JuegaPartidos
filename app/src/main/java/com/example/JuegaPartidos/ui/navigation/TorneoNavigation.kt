package com.example.JuegaPartidos.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.JuegaPartidos.di.AppContainer
import com.example.JuegaPartidos.ui.screens.auth.LoginScreen
import com.example.JuegaPartidos.ui.screens.auth.RegistroScreen
import com.example.JuegaPartidos.ui.screens.equipos.EquipoFormScreen
import com.example.JuegaPartidos.ui.screens.equipos.EquiposScreen
import com.example.JuegaPartidos.ui.screens.partidos.PartidoFormScreen
import com.example.JuegaPartidos.ui.screens.partidos.PartidosScreen
import com.example.JuegaPartidos.ui.screens.perfil.PerfilScreen
import com.example.JuegaPartidos.ui.screens.splash.SplashScreen
import com.example.JuegaPartidos.ui.screens.torneos.TorneoDetalleScreen
import com.example.JuegaPartidos.ui.screens.torneos.TorneoFormScreen
import com.example.JuegaPartidos.ui.screens.torneos.TorneosScreen
import kotlinx.coroutines.launch

@Composable
fun TorneoNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()

    val haySesion by container.authRepository.haySesion.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(haySesion) {
        if (!haySesion && navigator.current !in listOf(Splash, Login, Registro)) navigator.replaceAll(Login)
    }
    val salir: () -> Unit = { scope.launch { container.authRepository.logout() } }
    val volver: () -> Unit = { navigator.goBack() }
    val tabActual = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (tabActual != null) NavigationBar {
                TopLevelDestination.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == tabActual,
                        onClick = { navigator.switchTab(tab) },
                        icon = { Icon(tab.icon, tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Splash> { SplashScreen(onResultado = { navigator.replaceAll(if (it) Torneos else Login) }) }
                entry<Login> { LoginScreen(onEntrar = { navigator.replaceAll(Torneos) }, onIrARegistro = { navigator.navigate(Registro) }) }
                entry<Registro> { RegistroScreen(onVolver = volver, onRegistrado = { navigator.replaceAll(Torneos) }) }

                entry<Torneos> { TorneosScreen({ navigator.navigate(TorneoForm()) }, { navigator.navigate(TorneoDetalle(it)) }, salir) }
                entry<TorneoDetalle> { TorneoDetalleScreen(it.id, volver, { id -> navigator.navigate(TorneoForm(id)) }) }
                entry<TorneoForm> { TorneoFormScreen(it.id, volver) }

                entry<Equipos> { EquiposScreen({ navigator.navigate(EquipoForm()) }, { navigator.navigate(EquipoForm(it)) }, salir) }
                entry<EquipoForm> { EquipoFormScreen(it.id, volver) }

                entry<Partidos> { PartidosScreen({ navigator.navigate(PartidoForm()) }, { navigator.navigate(PartidoForm(it)) }, salir) }
                entry<PartidoForm> { PartidoFormScreen(it.id, volver) }

                entry<Perfil> { PerfilScreen(onVerTorneo = { navigator.navigate(TorneoDetalle(it)) }, onSalir = salir) }
            },
        )
    }
}
