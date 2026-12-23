package com.ricardocarvalho.mapacampusrussas.di

import com.ricardocarvalho.mapacampusrussas.data.remote.PoiRemoteDataSource
import com.ricardocarvalho.mapacampusrussas.data.remote.SupabasePoiRemoteDataSource
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import org.koin.dsl.module

fun networkModule(url: String, publishableKey: String) = module {
    single {
        check(url.isNotBlank() && publishableKey.isNotBlank()) { "Supabase não configurado" }
        createSupabaseClient(url, publishableKey) {
            defaultLogLevel = LogLevel.NONE
            install(Postgrest)
        }
    }
    single<PoiRemoteDataSource> { SupabasePoiRemoteDataSource(get()) }
}
