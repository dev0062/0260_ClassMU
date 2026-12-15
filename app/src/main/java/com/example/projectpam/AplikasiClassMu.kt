package com.example.projectpam

import android.app.Application
import com.example.projectpam.utils.di.AppContainer
import com.example.projectpam.utils.di.DefaultAppContainer

/**
 * Application class ClassMU sebagai Composition Root Clean Architecture.
 */
class AplikasiClassMu : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
