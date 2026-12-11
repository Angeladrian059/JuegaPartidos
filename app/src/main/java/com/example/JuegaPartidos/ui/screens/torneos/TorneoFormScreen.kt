package com.example.JuegaPartidos.ui.screens.torneos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.BotonGuardar
import com.example.JuegaPartidos.ui.components.CampoTexto
import com.example.JuegaPartidos.ui.components.PantallaForm

@Composable
fun TorneoFormScreen(
    id: Int?,
    onVolver: () -> Unit,
    vm: TorneoFormViewModel = viewModel(factory = TorneoFormViewModel.factory(id)),
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.guardado) { if (s.guardado) onVolver() }

    PantallaForm(if (id == null) "Nuevo torneo" else "Editar torneo", onVolver) {
        CampoTexto(s.nombre, { vm.cambiar(s.copy(nombre = it)) }, "Nombre *", s.errores["nombre"])
        CampoTexto(s.sede, { vm.cambiar(s.copy(sede = it)) }, "Sede o ciudad", s.errores["sede"])
        CampoTexto(s.premio, { vm.cambiar(s.copy(premio = it)) }, "Premio", s.errores["premio"])
        BotonGuardar("Guardar", s.cargando, s.error, vm::guardar)
    }
}
