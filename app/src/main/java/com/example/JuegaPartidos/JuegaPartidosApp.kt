package com.example.JuegaPartidos

import android.app.Application
import com.example.JuegaPartidos.di.AppContainer

class JuegaPartidosApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
