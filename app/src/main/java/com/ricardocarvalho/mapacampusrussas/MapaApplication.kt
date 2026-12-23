package com.ricardocarvalho.mapacampusrussas

import android.app.Application
import com.ricardocarvalho.mapacampusrussas.di.catalogModule
import com.ricardocarvalho.mapacampusrussas.di.databaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MapaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MapaApplication)
            modules(databaseModule, catalogModule)
        }
    }
}
