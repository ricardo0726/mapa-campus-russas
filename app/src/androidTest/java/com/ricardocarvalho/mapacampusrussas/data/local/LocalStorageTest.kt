package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class LocalStorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @get:Rule
    val folder = TemporaryFolder(context.cacheDir)

    @Test
    fun koinSharesDatabaseAndProvidesLocalDependencies() {
        val graph = GlobalContext.get()
        assertSame(graph.get<AppDatabase>(), graph.get<AppDatabase>())
        assertSame(graph.get<AppDatabase>().poiDao(), graph.get<PoiDao>())
        assertNotNull(graph.get<AppDatabase>().openHelper.databaseName)
        assertNotNull(graph.get<SyncPreferences>())
    }

    @Test
    fun timestampStartsUnset() = runBlocking {
        withPreferences { assertNull(it.getLastSyncTimestamp()) }
    }

    @Test
    fun latestTimestampSurvivesReopening() = runBlocking {
        val latest = 1_800_000_000_123L
        withPreferences {
            it.recordSuccessfulSync(latest - 1000)
            it.recordSuccessfulSync(latest)
        }
        withPreferences { assertEquals(latest, it.getLastSyncTimestamp()) }
    }

    private suspend fun withPreferences(block: suspend (SyncPreferences) -> Unit) {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            folder.root.resolve("sync.preferences_pb")
        }
        try {
            block(SyncPreferences(store))
        } finally {
            job.cancelAndJoin()
        }
    }
}
