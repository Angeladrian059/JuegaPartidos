package com.example.JuegaPartidos.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.UiState
import com.example.JuegaPartidos.ui.components.TarjetaItem
import com.example.JuegaPartidos.ui.fecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVerTorneo: (Int) -> Unit,
    onSalir: () -> Unit,
    vm: PerfilViewModel = viewModel(factory = PerfilViewModel.Factory),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil") },
                actions = { IconButton(onClick = { vm.cargar() }) { Icon(Icons.Filled.Refresh, "Recargar") } }
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = estado) {
                UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Error -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(e.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.cargar() }) { Text("Reintentar") }
                }
                is UiState.Success -> Contenido(e.data, onVerTorneo, onSalir)
            }
        }
    }
}

@Composable
private fun Contenido(p: Perfil, onVerTorneo: (Int) -> Unit, onSalir: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.AccountCircle, null, Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
            Text(p.usuario.name, style = MaterialTheme.typography.headlineSmall)
            Text(p.usuario.email, style = MaterialTheme.typography.bodyMedium)
            p.usuario.createdAt?.let { Text("Miembro desde ${fecha(it)}", style = MaterialTheme.typography.bodySmall) }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Dato("Torneos", p.torneos.size, Modifier.weight(1f))
            Dato("Equipos", p.torneos.sumOf { it.equipos.size }, Modifier.weight(1f))
        }

        Text("Mis torneos", style = MaterialTheme.typography.titleMedium)
        if (p.torneos.isEmpty()) Text("Todavía no has creado torneos.")
        p.torneos.forEach { t ->
            TarjetaItem(
                titulo = t.nombre,
                subtitulo = listOfNotNull("${t.equipos.size} equipos", t.sede, t.premio?.let { "Premio: $it" }).joinToString(" · "),
                onClick = { onVerTorneo(t.idTorneo) },
            )
        }

        OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Filled.Logout, null)
            Text("Cerrar sesión", Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: Int, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$valor", style = MaterialTheme.typography.headlineMedium)
            Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
