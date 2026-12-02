package com.example.projectpam

import android.app.Application
import com.example.projectpam.data.repository.ContainerApp
import com.example.projectpam.data.repository.ContainerDataApp

/**
 * Application class ClassMU (selaras pola AplikasiSiswa pada Praktikum 8 & 10).
 */
class AplikasiClassMu : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
    }
}
