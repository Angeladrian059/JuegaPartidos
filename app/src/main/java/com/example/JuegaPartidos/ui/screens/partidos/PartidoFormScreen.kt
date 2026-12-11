package com.example.JuegaPartidos.ui.screens.partidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.JuegaPartidos.ui.components.*

@Composable
fun PartidoFormScreen(
    id: Int?,
    onVolver: () -> Unit,
    vm: PartidoFormViewModel = viewModel(factory = PartidoFormViewModel.factory(id)),
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.guardado) { if (s.guardado) onVolver() }

    PantallaForm(if (id == null) "Nuevo partido" else "Editar partido", onVolver) {
        CampoTexto(s.fecha, { vm.cambiar(s.copy(fecha = it)) }, "Fecha * (AAAA-MM-DD)", s.errores["fecha"])
        CampoTexto(s.estadio, { vm.cambiar(s.copy(estadio = it)) }, "Estadio", s.errores["estadio"])
        CampoTexto(s.jornada, { vm.cambiar(s.copy(jornada = it.filter(Char::isDigit))) }, "Jornada", s.errores["jornada"], KeyboardType.Number)
        val local = s.equipos.find { it.idEquipo == s.idLocal }
        val rivales = s.equipos.filter { it.idTorneo == local?.idTorneo && it.idEquipo != s.idLocal }
        Selector(
            "Equipo local *", s.equipos, local, { "${it.nombre} (${it.torneo?.nombre})" },
            { nuevo ->
                val visitante = s.equipos.find { it.idEquipo == s.idVisitante }
                val sigue = visitante != null && visitante.idTorneo == nuevo.idTorneo && visitante.idEquipo != nuevo.idEquipo
                vm.cambiar(s.copy(idLocal = nuevo.idEquipo, idVisitante = if (sigue) s.idVisitante else null))
            },
            s.errores["id_local"],
        )
        Selector(
            "Equipo visitante *", rivales, rivales.find { it.idEquipo == s.idVisitante }, { it.nombre },
            { vm.cambiar(s.copy(idVisitante = it.idEquipo)) }, s.errores["id_visitante"],
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(s.golesLocal, { vm.cambiar(s.copy(golesLocal = it.filter(Char::isDigit))) }, "Goles local", s.errores["goles_local"], KeyboardType.Number, Modifier.weight(1f))
            CampoTexto(s.golesVisitante, { vm.cambiar(s.copy(golesVisitante = it.filter(Char::isDigit))) }, "Goles visitante", s.errores["goles_visitante"], KeyboardType.Number, Modifier.weight(1f))
        }
        BotonGuardar("Guardar", s.cargando, s.error, vm::guardar)
    }
}
