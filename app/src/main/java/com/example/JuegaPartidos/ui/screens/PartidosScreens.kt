package com.example.JuegaPartidos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.JuegaPartidos.data.model.Partido
import com.example.JuegaPartidos.ui.viewmodel.EquiposViewModel
import com.example.JuegaPartidos.ui.viewmodel.PartidosViewModel
import com.example.juegapartidos.ui.components.ConfirmarEliminar
import com.example.juegapartidos.ui.components.ListaConEstado
import com.example.juegapartidos.ui.components.MensajeEnSnackbar
import com.example.juegapartidos.ui.components.Selector
import com.example.juegapartidos.ui.components.TarjetaItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidosScreen(
    vm: PartidosViewModel,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onSalir: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    var partidoPorEliminar by remember { mutableStateOf<Partido?>(null) }

    LaunchedEffect(Unit) {
        vm.cargar()
    }

    MensajeEnSnackbar(
        mensaje = vm.mensaje,
        snackbar = snackbar,
        onMostrado = vm::mensajeMostrado
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partidos") },
                actions = {
                    IconButton(onClick = onSalir) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Agregar partido"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        ListaConEstado(
            cargando = vm.cargando,
            vacia = vm.partidos.isEmpty(),
            textoVacio = "No hay partidos. Toca + para programar uno.",
            modifier = Modifier.padding(padding)
        ) {
            items(
                items = vm.partidos,
                key = { it.idPartido }
            ) { partido ->
                val local = partido.equipoLocal?.nombre ?: "Local"
                val visitante = partido.equipoVisitante?.nombre ?: "Visitante"

                val detalles = listOfNotNull(
                    partido.fecha,
                    partido.jornada?.let { "Jornada $it" },
                    partido.estadio?.takeIf { it.isNotBlank() }
                )

                TarjetaItem(
                    titulo = "$local ${partido.golesLocal} - ${partido.golesVisitante} $visitante",
                    subtitulo = detalles.joinToString(" · "),
                    onClick = { onEditar(partido.idPartido) },
                    onEliminar = { partidoPorEliminar = partido }
                )
            }
        }
    }

    partidoPorEliminar?.let { partido ->
        ConfirmarEliminar(
            texto = "¿Eliminar el partido del ${partido.fecha}?",
            onConfirmar = {
                partidoPorEliminar = null
                vm.eliminar(partido)
            },
            onCancelar = { partidoPorEliminar = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidoFormScreen(
    vm: PartidosViewModel,
    equiposVm: EquiposViewModel,
    id: Int,
    onVolver: () -> Unit
) {
    val original = vm.buscar(id)
    val snackbar = remember { SnackbarHostState() }

    var fecha by rememberSaveable(id) {
        mutableStateOf(original?.fecha.orEmpty())
    }
    var estadio by rememberSaveable(id) {
        mutableStateOf(original?.estadio.orEmpty())
    }
    var jornada by rememberSaveable(id) {
        mutableStateOf(original?.jornada?.toString().orEmpty())
    }
    var idLocal by rememberSaveable(id) {
        mutableStateOf(original?.idLocal)
    }
    var idVisitante by rememberSaveable(id) {
        mutableStateOf(original?.idVisitante)
    }
    var golesLocal by rememberSaveable(id) {
        mutableStateOf(original?.golesLocal?.toString() ?: "0")
    }
    var golesVisitante by rememberSaveable(id) {
        mutableStateOf(original?.golesVisitante?.toString() ?: "0")
    }

    LaunchedEffect(Unit) {
        equiposVm.cargar()
    }

    MensajeEnSnackbar(
        mensaje = vm.mensaje,
        snackbar = snackbar,
        onMostrado = vm::mensajeMostrado
    )
    MensajeEnSnackbar(
        mensaje = equiposVm.mensaje,
        snackbar = snackbar,
        onMostrado = equiposVm::mensajeMostrado
    )

    val equipos = equiposVm.equipos
    val local = equipos.find { it.idEquipo == idLocal }
    val visitante = equipos.find { it.idEquipo == idVisitante }
    val mismoEquipo = idLocal != null && idLocal == idVisitante
    val numeroJornada = jornada.toIntOrNull()
    val tantosLocal = golesLocal.toIntOrNull()
    val tantosVisitante = golesVisitante.toIntOrNull()

    val puedeGuardar = fecha.isNotBlank() &&
            local != null && visitante != null && !mismoEquipo &&
            (jornada.isBlank() || numeroJornada != null) &&
            tantosLocal != null && tantosVisitante != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (id == 0) "Nuevo partido" else "Editar partido")
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a partidos"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                label = { Text("Fecha del partido *") },
                placeholder = { Text("AAAA-MM-DD") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estadio,
                onValueChange = { estadio = it },
                label = { Text("Estadio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jornada,
                onValueChange = { jornada = it.filter(Char::isDigit) },
                label = { Text("Jornada") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Selector(
                etiqueta = "Equipo local *",
                opciones = equipos,
                seleccionado = local,
                texto = { it.nombre },
                onSeleccion = { idLocal = it.idEquipo }
            )

            Selector(
                etiqueta = "Equipo visitante *",
                opciones = equipos,
                seleccionado = visitante,
                texto = { it.nombre },
                onSeleccion = { idVisitante = it.idEquipo },
                error = if (mismoEquipo) "Elige un equipo distinto al local." else null
            )

            if (!equiposVm.cargando && equipos.size < 2) {
                Text("Necesitas dos equipos registrados para programar un partido.")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = golesLocal,
                    onValueChange = { golesLocal = it.filter(Char::isDigit) },
                    label = { Text("Goles local") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = golesVisitante,
                    onValueChange = { golesVisitante = it.filter(Char::isDigit) },
                    label = { Text("Goles visitante") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    val equipoLocal = local ?: return@Button
                    val equipoVisitante = visitante ?: return@Button
                    val marcadorLocal = tantosLocal ?: return@Button
                    val marcadorVisitante = tantosVisitante ?: return@Button

                    vm.guardar(
                        partido = Partido(
                            idPartido = id,
                            fecha = fecha.trim(),
                            estadio = estadio.trim().ifBlank { null },
                            jornada = numeroJornada,
                            idLocal = equipoLocal.idEquipo,
                            idVisitante = equipoVisitante.idEquipo,
                            golesLocal = marcadorLocal,
                            golesVisitante = marcadorVisitante
                        ),
                        alTerminar = onVolver
                    )
                },
                enabled = puedeGuardar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}