package com.ricardocarvalho.mapacampusrussas.di

import com.ricardocarvalho.mapacampusrussas.data.local.AppDatabase
import com.ricardocarvalho.mapacampusrussas.data.local.PoiDao
import com.ricardocarvalho.mapacampusrussas.data.local.SyncPreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Permite verificar o grafo real do Hilt nos testes instrumentados de debug. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface LocalStorageEntryPoint {
    fun database(): AppDatabase
    fun poiDao(): PoiDao
    fun syncPreferences(): SyncPreferences
}
