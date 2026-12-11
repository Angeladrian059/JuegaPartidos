package com.example.JuegaPartidos.ui.screens.equipos

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.ui.components.*

@Composable
fun EquiposScreen(
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onSalir: () -> Unit,
    vm: EquiposViewModel = viewModel(factory = EquiposViewModel.Factory),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Equipo?>(null) }
    LaunchedEffect(Unit) { vm.mensajes.collect { snackbar.showSnackbar(it) } }

    PantallaLista("Equipos", onNuevo, onSalir, snackbar, { vm.cargar() }) {
        ListaEstado(estado, "No hay equipos. Toca + para agregar uno.", { vm.cargar() }, { it.idEquipo }) { e ->
            TarjetaItem(
                titulo = e.nombre,
                subtitulo = listOfNotNull(e.torneo?.nombre, e.ciudad, e.entrenador?.let { "DT: $it" }).joinToString(" · "),
                onClick = { onEditar(e.idEquipo) },
                onEliminar = { porEliminar = e },
            )
        }
    }

    porEliminar?.let { e ->
        ConfirmarEliminar(
            "¿Eliminar ${e.nombre}?",
            onConfirmar = { vm.eliminar(e); porEliminar = null },
            onCancelar = { porEliminar = null },
        )
    }
}
