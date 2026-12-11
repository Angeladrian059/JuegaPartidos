package com.example.JuegaPartidos.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.JuegaPartidos.ui.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    titulo: String,
    onNuevo: () -> Unit,
    onSalir: () -> Unit,
    snackbar: SnackbarHostState,
    onRecargar: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                actions = {
                    IconButton(onClick = onRecargar) { Icon(Icons.Filled.Refresh, "Recargar") }
                    IconButton(onClick = onSalir) { Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión") }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = onNuevo) { Icon(Icons.Filled.Add, "Nuevo") } },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize(), content = contenido)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaForm(titulo: String, onVolver: () -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
fun <T> ListaEstado(
    estado: UiState<List<T>>,
    textoVacio: String,
    onReintentar: () -> Unit,
    key: (T) -> Any,
    item: @Composable (T) -> Unit,
) {
    when (estado) {
        UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(estado.message, color = MaterialTheme.colorScheme.error)
            Button(onClick = onReintentar, modifier = Modifier.padding(top = 12.dp)) { Text("Reintentar") }
        }
        is UiState.Success ->
            if (estado.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) { Text(textoVacio) }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(estado.data, key = key) { item(it) }
                }
            }
    }
}

@Composable
fun TarjetaItem(
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit,
    onEliminar: (() -> Unit)? = null,
    extra: @Composable () -> Unit = {},
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                if (subtitulo.isNotBlank()) Text(subtitulo, style = MaterialTheme.typography.bodyMedium)
            }
            extra()
            if (onEliminar != null) IconButton(onClick = onEliminar) { Icon(Icons.Filled.Delete, "Eliminar") }
        }
    }
}

@Composable
fun ConfirmarEliminar(texto: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Confirmar") },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) { { Text(error) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = modifier,
    )
}

@Composable
fun CampoPassword(etiqueta: String, valor: String, onCambio: (String) -> Unit, error: String? = null) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
            }
        },
        isError = error != null,
        supportingText = if (error != null) { { Text(error) } } else null,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun <T> Selector(
    etiqueta: String,
    opciones: List<T>,
    seleccionado: T?,
    texto: (T) -> String,
    onSeleccion: (T) -> Unit,
    error: String? = null,
) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = seleccionado?.let(texto) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
            isError = error != null,
            supportingText = if (error != null) { { Text(error) } } else null,
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { abierto = true })
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(text = { Text(texto(opcion)) }, onClick = { onSeleccion(opcion); abierto = false })
            }
        }
    }
}

@Composable
fun BotonGuardar(texto: String, cargando: Boolean, error: String?, onClick: () -> Unit) {
    if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
    Button(onClick = onClick, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
        if (cargando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(texto)
    }
}
