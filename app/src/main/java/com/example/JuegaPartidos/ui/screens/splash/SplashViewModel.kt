package com.example.JuegaPartidos.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JuegaPartidos.data.repository.AuthRepository
import com.example.JuegaPartidos.di.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SplashViewModel(repo: AuthRepository) : ViewModel() {

    val haySesion: StateFlow<Boolean?> = repo.haySesion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    companion object {
        val Factory = viewModelFactory { initializer { SplashViewModel(appContainer.authRepository) } }
    }
}
