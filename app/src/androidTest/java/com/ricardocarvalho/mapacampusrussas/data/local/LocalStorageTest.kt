package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ricardocarvalho.mapacampusrussas.di.LocalStorageEntryPoint
import dagger.hilt.android.EntryPointAccessors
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

@RunWith(AndroidJUnit4::class)
class LocalStorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @get:Rule
    val folder = TemporaryFolder(context.cacheDir)

    @Test
    fun hiltSharesDatabaseAndProvidesLocalDependencies() {
        val graph = EntryPointAccessors.fromApplication(context, LocalStorageEntryPoint::class.java)
        assertSame(graph.database(), graph.database())
        assertSame(graph.database().poiDao(), graph.poiDao())
        assertNotNull(graph.database().openHelper.databaseName)
        assertNotNull(graph.syncPreferences())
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
