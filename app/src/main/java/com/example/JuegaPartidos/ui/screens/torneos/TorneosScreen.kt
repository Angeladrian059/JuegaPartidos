package com.example.JuegaPartidos.ui.screens.torneos

import androidx.compose.material3.AssistChip
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.*

@Composable
fun TorneosScreen(
    onNuevo: () -> Unit,
    onVer: (Int) -> Unit,
    onSalir: () -> Unit,
    vm: TorneosViewModel = viewModel(factory = TorneosViewModel.Factory),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    PantallaLista("Torneos", onNuevo, onSalir, snackbar, { vm.cargar() }) {
        ListaEstado(estado, "No hay torneos. Toca + para crear uno.", { vm.cargar() }, { it.idTorneo }) { t ->
            TarjetaItem(
                titulo = t.nombre,
                subtitulo = listOfNotNull(
                    "De: ${t.user?.name ?: "?"}",
                    "${t.equipos.size} equipos",
                    t.sede,
                ).joinToString(" · "),
                onClick = { onVer(t.idTorneo) },
                extra = { if (t.esMio) AssistChip(onClick = { onVer(t.idTorneo) }, label = { Text("Tuyo") }) },
            )
        }
    }
}
