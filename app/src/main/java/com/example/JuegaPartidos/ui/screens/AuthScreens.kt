package com.example.JuegaPartidos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsSoccer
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
import com.example.JuegaPartidos.ui.viewmodel.AuthViewModel
import com.example.juegapartidos.ui.components.MensajeEnSnackbar

@Composable
fun CampoPassword(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String? = null
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Filled.VisibilityOff
                    } else {
                        Icons.Filled.Visibility
                    },
                    contentDescription = if (visible) {
                        "Ocultar contraseña"
                    } else {
                        "Mostrar contraseña"
                    }
                )
            }
        },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        }
    )
}

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    onIrARegistro: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    MensajeEnSnackbar(
        mensaje = vm.error,
        snackbar = snackbar,
        onMostrado = vm::errorMostrado
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Icon(
                imageVector = Icons.Filled.SportsSoccer,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "JuegaPartidos",
                style = MaterialTheme.typography.headlineMedium
            )

            Text("Inicia sesión para continuar")

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            CampoPassword(
                etiqueta = "Contraseña",
                valor = password,
                onCambio = { password = it }
            )

            Button(
                onClick = { vm.login(email, password) },
                enabled = email.isNotBlank() &&
                        password.isNotBlank() &&
                        !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Iniciar sesión")
                }
            }

            TextButton(
                onClick = onIrARegistro,
                enabled = !vm.cargando
            ) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    vm: AuthViewModel,
    onVolver: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    val errorPassword = if (password.isNotEmpty() && password.length < 8) {
        "Mínimo 8 caracteres"
    } else {
        null
    }

    val errorConfirmacion = if (
        confirmacion.isNotEmpty() && confirmacion != password
    ) {
        "Las contraseñas no coinciden"
    } else {
        null
    }

    val formularioValido = nombre.isNotBlank() &&
            email.isNotBlank() &&
            password.length >= 8 &&
            confirmacion == password

    MensajeEnSnackbar(
        mensaje = vm.error,
        snackbar = snackbar,
        onMostrado = vm::errorMostrado
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(
                        onClick = onVolver,
                        enabled = !vm.cargando
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al inicio de sesión"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) }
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
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre") },
                singleLine = true
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            CampoPassword(
                etiqueta = "Contraseña",
                valor = password,
                onCambio = { password = it },
                error = errorPassword
            )

            CampoPassword(
                etiqueta = "Confirmar contraseña",
                valor = confirmacion,
                onCambio = { confirmacion = it },
                error = errorConfirmacion
            )

            Button(
                onClick = {
                    vm.registrar(nombre, email, password, confirmacion)
                },
                enabled = formularioValido && !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Registrarme")
                }
            }
        }
    }
}