package com.example.JuegaPartidos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.JuegaPartidos.ui.TorneoApp
import com.example.JuegaPartidos.ui.theme.JuegaPartidosTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            JuegaPartidosTheme {
                TorneoApp()
            }
        }
    }
}