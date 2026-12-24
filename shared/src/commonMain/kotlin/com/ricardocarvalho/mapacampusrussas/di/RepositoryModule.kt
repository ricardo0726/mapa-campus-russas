package com.ricardocarvalho.mapacampusrussas.di

import com.ricardocarvalho.mapacampusrussas.data.local.InitialCatalog
import com.ricardocarvalho.mapacampusrussas.data.repository.PoiRepositoryImpl
import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository
import org.koin.dsl.module

val repositoryModule = module {
    single { InitialCatalog(get()) }
    // A resolução do cliente fica adiada até uma solicitação de sincronização.
    single<PoiRepository> { PoiRepositoryImpl(get(), get(), get()) { get() } }
}
