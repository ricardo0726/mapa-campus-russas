package com.ricardocarvalho.mapacampusrussas.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.ricardocarvalho.mapacampusrussas.data.local.AppDatabase
import com.ricardocarvalho.mapacampusrussas.data.local.MIGRATION_1_2
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val Context.syncDataStore by preferencesDataStore(name = "poi_sync")

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "mapa_campus_russas.db")
            .addMigrations(MIGRATION_1_2)
            .build()
    }
    single<DataStore<Preferences>> { androidContext().syncDataStore }
}
