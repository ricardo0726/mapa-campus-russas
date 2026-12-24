package com.ricardocarvalho.mapacampusrussas

import android.app.Application
import com.ricardocarvalho.mapacampusrussas.di.catalogModule
import com.ricardocarvalho.mapacampusrussas.di.databaseModule
import com.ricardocarvalho.mapacampusrussas.di.networkModule
import com.ricardocarvalho.mapacampusrussas.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MapaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MapaApplication)
            modules(
                databaseModule,
                catalogModule,
                repositoryModule,
                networkModule(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            )
        }
    }
}
