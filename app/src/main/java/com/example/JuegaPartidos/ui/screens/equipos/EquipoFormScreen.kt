package com.example.JuegaPartidos.ui.screens.equipos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.BotonGuardar
import com.example.JuegaPartidos.ui.components.CampoTexto
import com.example.JuegaPartidos.ui.components.PantallaForm
import com.example.JuegaPartidos.ui.components.Selector

@Composable
fun EquipoFormScreen(
    id: Int?,
    onVolver: () -> Unit,
    vm: EquipoFormViewModel = viewModel(factory = EquipoFormViewModel.factory(id)),
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.guardado) { if (s.guardado) onVolver() }

    PantallaForm(if (id == null) "Nuevo equipo" else "Editar equipo", onVolver) {
        if (id == null) Selector(
            "Torneo *", s.torneos, s.torneos.find { it.idTorneo == s.idTorneo }, { it.nombre },
            { vm.cambiar(s.copy(idTorneo = it.idTorneo)) }, s.errores["id_torneo"],
        )
        CampoTexto(s.nombre, { vm.cambiar(s.copy(nombre = it)) }, "Nombre *", s.errores["nombre"])
        CampoTexto(s.ciudad, { vm.cambiar(s.copy(ciudad = it)) }, "Ciudad", s.errores["ciudad"])
        CampoTexto(s.entrenador, { vm.cambiar(s.copy(entrenador = it)) }, "Entrenador", s.errores["entrenador"])
        CampoTexto(s.fechaFundacion, { vm.cambiar(s.copy(fechaFundacion = it)) }, "Fundación (AAAA-MM-DD)", s.errores["fecha_fundacion"])
        BotonGuardar("Guardar", s.cargando, s.error, vm::guardar)
    }
}
