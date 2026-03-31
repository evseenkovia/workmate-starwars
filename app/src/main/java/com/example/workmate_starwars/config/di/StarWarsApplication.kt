package com.example.workmate_starwars.config.di

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class StarWarsApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@StarWarsApplication)
            modules(appModule)
        }
    }
}