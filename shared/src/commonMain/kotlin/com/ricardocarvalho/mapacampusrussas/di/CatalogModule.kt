package com.ricardocarvalho.mapacampusrussas.di

import com.ricardocarvalho.mapacampusrussas.data.local.AppDatabase
import com.ricardocarvalho.mapacampusrussas.data.local.SyncPreferences
import com.ricardocarvalho.mapacampusrussas.domain.usecase.GetPoisUseCase
import com.ricardocarvalho.mapacampusrussas.domain.usecase.ObservePoiByIdUseCase
import com.ricardocarvalho.mapacampusrussas.domain.usecase.SearchPoiUseCase
import com.ricardocarvalho.mapacampusrussas.domain.usecase.SyncPoiDataUseCase
import org.koin.dsl.module

val catalogModule = module {
    single { get<AppDatabase>().poiDao() }
    single { SyncPreferences(get()) }
    factory { GetPoisUseCase(get()) }
    factory { ObservePoiByIdUseCase(get()) }
    factory { SearchPoiUseCase(get()) }
    factory { SyncPoiDataUseCase(get()) }
}
