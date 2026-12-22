package com.ricardocarvalho.mapacampusrussas.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.ricardocarvalho.mapacampusrussas.data.local.AppDatabase
import com.ricardocarvalho.mapacampusrussas.data.local.MIGRATION_1_2
import com.ricardocarvalho.mapacampusrussas.data.local.PoiDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.syncDataStore by preferencesDataStore(name = "poi_sync")

/** Recursos locais compartilhados durante a vida do processo do aplicativo. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "mapa_campus_russas.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    @Singleton
    fun providePoiDao(database: AppDatabase): PoiDao = database.poiDao()

    @Provides
    @Singleton
    fun provideSyncDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.syncDataStore
}
