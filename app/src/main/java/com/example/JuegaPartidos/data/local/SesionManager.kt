package com.example.JuegaPartidos.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Archivo de preferencias donde se guarda la sesión (sobrevive al cerrar la app)
private val Context.dataStore by preferencesDataStore(name = "sesion")

class SesionManager(private val context: Context) {

    private val TOKEN = stringPreferencesKey("token")
    private val NOMBRE = stringPreferencesKey("nombre")

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val nombre: Flow<String?> = context.dataStore.data.map { it[NOMBRE] }

    suspend fun guardar(token: String, nombre: String) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[NOMBRE] = nombre
        }
    }

    suspend fun borrar() {
        context.dataStore.edit { it.clear() }
    }
}
