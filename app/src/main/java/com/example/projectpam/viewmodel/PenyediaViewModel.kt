package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.projectpam.AplikasiClassMu

/**
 * Factory ViewModel (selaras pola PenyediaViewModel pada Praktikum 8 & 10).
 */
fun CreationExtras.aplikasiClassMu(): AplikasiClassMu = (
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiClassMu
)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = aplikasiClassMu().container
            ClassMuViewModel(
                repository = container.classMuRepository,
                sessionManager = container.sessionManager
            )
        }
    }
}
