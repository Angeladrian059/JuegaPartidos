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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.JuegaPartidos.data.model.Jugador
import com.example.JuegaPartidos.ui.viewmodel.EquiposViewModel
import com.example.JuegaPartidos.ui.viewmodel.JugadoresViewModel
import com.example.juegapartidos.ui.components.ConfirmarEliminar
import com.example.juegapartidos.ui.components.ListaConEstado
import com.example.juegapartidos.ui.components.MensajeEnSnackbar
import com.example.juegapartidos.ui.components.Selector
import com.example.juegapartidos.ui.components.TarjetaItem

private val posiciones = listOf("Portero", "Defensa", "Medio", "Delantero")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JugadoresScreen(
    vm: JugadoresViewModel,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onSalir: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    var jugadorPorEliminar by remember { mutableStateOf<Jugador?>(null) }
    var soloConGoles by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.cargar()
    }

    MensajeEnSnackbar(
        mensaje = vm.mensaje,
        snackbar = snackbar,
        onMostrado = vm::mensajeMostrado
    )

    // El filtro se aplica a la lista que ya cargó el ViewModel.
    val jugadoresVisibles = if (soloConGoles) {
        vm.jugadores
            .filter { it.goles > 0 }
            .sortedByDescending { it.goles }
    } else {
        vm.jugadores
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jugadores") },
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
                    contentDescription = "Agregar jugador"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            FilterChip(
                selected = soloConGoles,
                onClick = { soloConGoles = !soloConGoles },
                label = { Text("Goles") },
                leadingIcon = if (soloConGoles) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            ListaConEstado(
                cargando = vm.cargando,
                vacia = jugadoresVisibles.isEmpty(),
                textoVacio = if (soloConGoles) {
                    "Ningún jugador ha anotado goles."
                } else {
                    "No hay jugadores. Toca + para agregar uno."
                },
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = jugadoresVisibles,
                    key = { it.idJugador }
                ) { jugador ->
                    val detalles = listOfNotNull(
                        jugador.equipo?.nombre,
                        jugador.posicion,
                        jugador.numeroCamiseta?.let { "Camiseta #$it" }
                    )

                    TarjetaItem(
                        titulo = "${jugador.nombre} ${jugador.apellido}",
                        subtitulo = detalles.joinToString(" · "),
                        onClick = { onEditar(jugador.idJugador) },
                        onEliminar = { jugadorPorEliminar = jugador },
                        extra = {
                            Text(
                                text = "Goles: ${jugador.goles}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            }
        }
    }

    jugadorPorEliminar?.let { jugador ->
        ConfirmarEliminar(
            texto = "¿Eliminar a ${jugador.nombre} ${jugador.apellido}?",
            onConfirmar = {
                jugadorPorEliminar = null
                vm.eliminar(jugador)
            },
            onCancelar = { jugadorPorEliminar = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JugadorFormScreen(
    vm: JugadoresViewModel,
    equiposVm: EquiposViewModel,
    id: Int,
    onVolver: () -> Unit
) {
    val original = vm.buscar(id)
    val snackbar = remember { SnackbarHostState() }

    var nombre by rememberSaveable(id) {
        mutableStateOf(original?.nombre.orEmpty())
    }
    var apellido by rememberSaveable(id) {
        mutableStateOf(original?.apellido.orEmpty())
    }
    var fechaNacimiento by rememberSaveable(id) {
        mutableStateOf(original?.fechaNacimiento.orEmpty())
    }
    var posicion by rememberSaveable(id) {
        mutableStateOf(original?.posicion)
    }
    var camiseta by rememberSaveable(id) {
        mutableStateOf(original?.numeroCamiseta?.toString().orEmpty())
    }
    var goles by rememberSaveable(id) {
        mutableStateOf(original?.goles?.toString() ?: "0")
    }
    var idEquipo by rememberSaveable(id) {
        mutableStateOf(original?.idEquipo)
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

    val equipoSeleccionado = equiposVm.equipos.find { it.idEquipo == idEquipo }
    val numeroCamiseta = camiseta.toIntOrNull()
    val cantidadGoles = goles.toIntOrNull()
    val camisetaValida = camiseta.isBlank() ||
            (numeroCamiseta != null && numeroCamiseta in 1..99)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (id == 0) "Nuevo jugador" else "Editar jugador")
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a jugadores"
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
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = apellido,
                onValueChange = { apellido = it },
                label = { Text("Apellido *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = fechaNacimiento,
                onValueChange = { fechaNacimiento = it },
                label = { Text("Fecha de nacimiento") },
                placeholder = { Text("AAAA-MM-DD") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Selector(
                etiqueta = "Posición",
                opciones = posiciones,
                seleccionado = posicion,
                texto = { it },
                onSeleccion = { posicion = it }
            )

            OutlinedTextField(
                value = camiseta,
                onValueChange = { camiseta = it.filter(Char::isDigit) },
                label = { Text("Número de camiseta (1–99)") },
                singleLine = true,
                isError = !camisetaValida,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = goles,
                onValueChange = { goles = it.filter(Char::isDigit) },
                label = { Text("Goles") },
                singleLine = true,
                isError = cantidadGoles == null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Selector(
                etiqueta = "Equipo *",
                opciones = equiposVm.equipos,
                seleccionado = equipoSeleccionado,
                texto = { it.nombre },
                onSeleccion = { idEquipo = it.idEquipo }
            )

            if (!equiposVm.cargando && equiposVm.equipos.isEmpty()) {
                Text("Necesitas un equipo registrado para asignar al jugador.")
            }

            Button(
                onClick = {
                    val equipo = equipoSeleccionado ?: return@Button
                    val totalGoles = cantidadGoles ?: return@Button

                    vm.guardar(
                        jugador = Jugador(
                            idJugador = id,
                            nombre = nombre.trim(),
                            apellido = apellido.trim(),
                            fechaNacimiento = fechaNacimiento.trim().ifBlank { null },
                            posicion = posicion,
                            numeroCamiseta = numeroCamiseta,
                            goles = totalGoles,
                            idEquipo = equipo.idEquipo
                        ),
                        alTerminar = onVolver
                    )
                },
                enabled = nombre.isNotBlank() &&
                        apellido.isNotBlank() &&
                        equipoSeleccionado != null &&
                        camisetaValida &&
                        cantidadGoles != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}