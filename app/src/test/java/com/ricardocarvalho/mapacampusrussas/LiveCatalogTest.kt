package com.ricardocarvalho.mapacampusrussas

import com.ricardocarvalho.mapacampusrussas.data.remote.PoiRemoteDataSource
import com.ricardocarvalho.mapacampusrussas.di.networkModule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.koin.dsl.koinApplication

class LiveCatalogTest {
    @Test
    fun readsPublishedCatalogAndSkipsUnchangedRevision() {
        assumeTrue(java.lang.Boolean.getBoolean("liveCatalog"))
        val app = koinApplication {
            modules(networkModule(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY))
        }
        try {
            val source = app.koin.get<PoiRemoteDataSource>()
            runBlocking {
                val catalog = checkNotNull(source.fetchIfChanged(null))
                assertTrue(catalog.pois.isNotEmpty())
                assertTrue(catalog.pois.all { it.vectorId.isNotBlank() && it.name.isNotBlank() })
                assertNull(source.fetchIfChanged(catalog.revision))
            }
        } finally {
            app.close()
        }
    }
}
