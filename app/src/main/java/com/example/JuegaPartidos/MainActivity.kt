package com.example.JuegaPartidos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.JuegaPartidos.ui.navigation.TorneoNavigation
import com.example.JuegaPartidos.ui.theme.JuegaPartidosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as JuegaPartidosApp).container
        setContent {
            JuegaPartidosTheme { TorneoNavigation(container) }
        }
    }
}
