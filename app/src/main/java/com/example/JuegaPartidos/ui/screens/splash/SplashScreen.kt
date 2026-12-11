package com.example.JuegaPartidos.ui.screens.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SplashScreen(
    onResultado: (Boolean) -> Unit,
    vm: SplashViewModel = viewModel(factory = SplashViewModel.Factory),
) {
    val haySesion by vm.haySesion.collectAsStateWithLifecycle()
    LaunchedEffect(haySesion) { haySesion?.let(onResultado) }

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.SportsSoccer, null, Modifier.size(96.dp), tint = MaterialTheme.colorScheme.primary)
        Text("TorneoFutbol", style = MaterialTheme.typography.headlineMedium)
        CircularProgressIndicator(Modifier.padding(top = 24.dp))
    }
}
