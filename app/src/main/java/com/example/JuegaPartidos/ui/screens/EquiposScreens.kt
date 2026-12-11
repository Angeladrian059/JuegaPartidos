package com.example.JuegaPartidos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.JuegaPartidos.data.model.Equipo
import com.example.JuegaPartidos.ui.viewmodel.EquiposViewModel
import com.example.juegapartidos.ui.components.ConfirmarEliminar
import com.example.juegapartidos.ui.components.ListaConEstado
import com.example.juegapartidos.ui.components.MensajeEnSnackbar
import com.example.juegapartidos.ui.components.TarjetaItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(
    vm: EquiposViewModel,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    onSalir: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    var equipoPorEliminar by remember { mutableStateOf<Equipo?>(null) }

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
                title = { Text("Equipos") },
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
                    contentDescription = "Agregar equipo"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        ListaConEstado(
            cargando = vm.cargando,
            vacia = vm.equipos.isEmpty(),
            textoVacio = "No hay equipos. Toca + para agregar uno.",
            modifier = Modifier.padding(padding)
        ) {
            items(
                items = vm.equipos,
                key = { equipo -> equipo.idEquipo }
            ) { equipo ->
                val detalles = listOfNotNull(
                    equipo.ciudad?.takeIf { it.isNotBlank() },
                    equipo.entrenador?.takeIf { it.isNotBlank() }
                        ?.let { "Entrenador: $it" }
                )

                TarjetaItem(
                    titulo = equipo.nombre,
                    subtitulo = detalles.joinToString(" · "),
                    onClick = { onEditar(equipo.idEquipo) },
                    onEliminar = { equipoPorEliminar = equipo }
                )
            }
        }
    }

    equipoPorEliminar?.let { equipo ->
        ConfirmarEliminar(
            texto = "¿Eliminar al equipo ${equipo.nombre}?",
            onConfirmar = {
                equipoPorEliminar = null
                vm.eliminar(equipo)
            },
            onCancelar = {
                equipoPorEliminar = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipoFormScreen(
    vm: EquiposViewModel,
    id: Int,
    onVolver: () -> Unit
) {
    val original = vm.buscar(id)
    val snackbar = remember { SnackbarHostState() }

    var nombre by rememberSaveable(id) {
        mutableStateOf(original?.nombre.orEmpty())
    }
    var ciudad by rememberSaveable(id) {
        mutableStateOf(original?.ciudad.orEmpty())
    }
    var entrenador by rememberSaveable(id) {
        mutableStateOf(original?.entrenador.orEmpty())
    }
    var fechaFundacion by rememberSaveable(id) {
        mutableStateOf(original?.fechaFundacion.orEmpty())
    }

    MensajeEnSnackbar(
        mensaje = vm.mensaje,
        snackbar = snackbar,
        onMostrado = vm::mensajeMostrado
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (id == 0) "Nuevo equipo" else "Editar equipo")
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a equipos"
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
                label = { Text("Nombre del equipo *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ciudad,
                onValueChange = { ciudad = it },
                label = { Text("Ciudad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = entrenador,
                onValueChange = { entrenador = it },
                label = { Text("Entrenador") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = fechaFundacion,
                onValueChange = { fechaFundacion = it },
                label = { Text("Fecha de fundación") },
                placeholder = { Text("AAAA-MM-DD") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val equipo = Equipo(
                        idEquipo = id,
                        nombre = nombre.trim(),
                        ciudad = ciudad.trim().ifBlank { null },
                        entrenador = entrenador.trim().ifBlank { null },
                        fechaFundacion = fechaFundacion.trim().ifBlank { null }
                    )

                    vm.guardar(
                        equipo = equipo,
                        alTerminar = onVolver
                    )
                },
                enabled = nombre.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}