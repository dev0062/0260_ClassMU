package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectpam.AplikasiClassMu
import com.example.projectpam.api.RetrofitApiClient

/**
 * Factory ViewModel Clean Architecture: menyuntikkan ClassMuUseCases & NetworkObserver dari AppContainer.
 */
fun CreationExtras.aplikasiClassMu(): AplikasiClassMu = (
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiClassMu
)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = aplikasiClassMu().container
            ClassMuViewModel(
                useCases = container.useCases,
                networkObserver = container.networkObserver,
                realtimeEvents = { token -> RetrofitApiClient.observeRealtimeSync(token) }
            )
        }
    }
}
