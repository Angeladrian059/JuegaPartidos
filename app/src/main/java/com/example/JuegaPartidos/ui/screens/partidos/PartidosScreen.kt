package com.example.JuegaPartidos.ui.screens.partidos

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.ui.components.*
import com.example.JuegaPartidos.ui.fecha

@Composable
fun PartidosScreen(
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onSalir: () -> Unit,
    vm: PartidosViewModel = viewModel(factory = PartidosViewModel.Factory),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Partido?>(null) }
    LaunchedEffect(Unit) { vm.mensajes.collect { snackbar.showSnackbar(it) } }

    PantallaLista("Partidos", onNuevo, onSalir, snackbar, { vm.cargar() }) {
        ListaEstado(estado, "No hay partidos. Toca + para programar uno.", { vm.cargar() }, { it.idPartido }) { p ->
            TarjetaItem(
                titulo = "${p.equipoLocal?.nombre} ${p.golesLocal} - ${p.golesVisitante} ${p.equipoVisitante?.nombre}",
                subtitulo = listOfNotNull(fecha(p.fecha), p.jornada?.let { "Jornada $it" }, p.estadio).joinToString(" · "),
                onClick = { onEditar(p.idPartido) },
                onEliminar = { porEliminar = p },
            )
        }
    }

    porEliminar?.let { p ->
        ConfirmarEliminar(
            "¿Eliminar el partido del ${fecha(p.fecha)}?",
            onConfirmar = { vm.eliminar(p); porEliminar = null },
            onCancelar = { porEliminar = null },
        )
    }
}
