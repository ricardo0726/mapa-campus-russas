package com.ricardocarvalho.mapacampusrussas

import android.app.Application
import androidx.work.WorkManager
import com.ricardocarvalho.mapacampusrussas.di.catalogModule
import com.ricardocarvalho.mapacampusrussas.di.databaseModule
import com.ricardocarvalho.mapacampusrussas.di.networkModule
import com.ricardocarvalho.mapacampusrussas.di.repositoryModule
import com.ricardocarvalho.mapacampusrussas.sync.CatalogSyncScheduler
import com.ricardocarvalho.mapacampusrussas.sync.NetworkMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.core.context.startKoin

class MapaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MapaApplication)
            modules(
                module {
                    single { NetworkMonitor(androidContext()) }
                    single { CatalogSyncScheduler(WorkManager.getInstance(androidContext())) }
                },
                databaseModule,
                catalogModule,
                repositoryModule,
                networkModule(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            )
        }
    }
}
