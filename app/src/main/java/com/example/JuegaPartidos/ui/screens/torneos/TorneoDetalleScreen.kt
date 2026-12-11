package com.example.JuegaPartidos.ui.screens.torneos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.data.model.Torneo
import com.example.JuegaPartidos.ui.UiState
import com.example.JuegaPartidos.ui.components.ConfirmarEliminar
import com.example.JuegaPartidos.ui.fecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorneoDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onEditar: (Int) -> Unit,
    vm: TorneoDetalleViewModel = viewModel(factory = TorneoDetalleViewModel.factory(id)),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val eliminado by vm.eliminado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.mensajes.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(eliminado) { if (eliminado) onVolver() }
    val torneo = (estado as? UiState.Success<Torneo>)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(torneo?.nombre ?: "Torneo") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } },
                actions = {
                    IconButton(onClick = { vm.cargar() }) { Icon(Icons.Filled.Refresh, "Recargar") }
                    if (torneo?.esMio == true) {
                        IconButton(onClick = { onEditar(id) }) { Icon(Icons.Filled.Edit, "Editar") }
                        IconButton(onClick = { confirmar = true }) { Icon(Icons.Filled.Delete, "Eliminar") }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = estado) {
                UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Error -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(e.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.cargar() }) { Text("Reintentar") }
                }
                is UiState.Success -> Detalle(e.data)
            }
        }
    }

    if (confirmar) {
        ConfirmarEliminar(
            "¿Eliminar el torneo ${torneo?.nombre}?",
            onConfirmar = { vm.eliminar(); confirmar = false },
            onCancelar = { confirmar = false },
        )
    }
}

@Composable
private fun Detalle(t: Torneo) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Dueño: ${t.user?.name ?: "?"}", style = MaterialTheme.typography.titleMedium)
        t.sede?.let { Text("Sede: $it") }
        t.premio?.let { Text("Premio: $it") }

        Text("Equipos (${t.equipos.size})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        if (t.equipos.isEmpty()) Text("Todavía no tiene equipos.")
        t.equipos.forEach { eq ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(eq.nombre, style = MaterialTheme.typography.bodyLarge)
                    val info = listOfNotNull(eq.ciudad, eq.entrenador?.let { "DT: $it" }).joinToString(" · ")
                    if (info.isNotBlank()) Text(info, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text("Partidos (${t.partidos.size})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        if (t.partidos.isEmpty()) Text("Todavía no tiene partidos.")
        t.partidos.forEach { p ->
            Text("${fecha(p.fecha)}  ${p.equipoLocal?.nombre} ${p.golesLocal} - ${p.golesVisitante} ${p.equipoVisitante?.nombre}")
        }
    }
}
