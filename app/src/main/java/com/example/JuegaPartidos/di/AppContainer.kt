package com.example.JuegaPartidos.di

import android.content.Context
import com.example.JuegaPartidos.data.local.SesionManager
import com.example.JuegaPartidos.data.remote.NetworkModule
import com.example.JuegaPartidos.data.repository.AuthRepository
import com.example.JuegaPartidos.data.repository.EquipoRepository
import com.example.JuegaPartidos.data.repository.PartidoRepository
import com.example.JuegaPartidos.data.repository.TorneoRepository

class AppContainer(context: Context) {
    private val sesion = SesionManager(context.applicationContext)
    private val api = NetworkModule.createApi(sesion)

    val authRepository = AuthRepository(api, sesion)
    val torneoRepository = TorneoRepository(api)
    val equipoRepository = EquipoRepository(api)
    val partidoRepository = PartidoRepository(api)
}
