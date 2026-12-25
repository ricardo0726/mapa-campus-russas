package com.ricardocarvalho.mapacampusrussas.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.ricardocarvalho.mapacampusrussas.data.local.AppDatabase
import com.ricardocarvalho.mapacampusrussas.data.local.InitialCatalog
import com.ricardocarvalho.mapacampusrussas.data.local.SyncPreferences
import com.ricardocarvalho.mapacampusrussas.data.remote.CatalogVersionDto
import com.ricardocarvalho.mapacampusrussas.data.remote.PoiDto
import com.ricardocarvalho.mapacampusrussas.data.remote.PoiRemoteDataSource
import com.ricardocarvalho.mapacampusrussas.data.remote.RemoteCatalog
import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import com.ricardocarvalho.mapacampusrussas.domain.usecase.GetPoisUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.koin.core.context.GlobalContext

class PoiRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    @get:Rule val folder = TemporaryFolder(context.cacheDir)
    private val job = SupervisorJob()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val dao = db.poiDao()
    private val preferences by lazy {
        SyncPreferences(PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            folder.root.resolve("sync.preferences_pb")
        })
    }
    private val revision = CatalogVersionDto(3, 1)
    private val room = PoiDto(
        id = "sala", vectorId = "p11-044", name = "Gabinete", category = "SALA_PROFESSORES",
        unit = "A", block = "B", floor = 0, aliases = listOf("GAB"), description = "Sala",
        latitude = null, longitude = null, photoUrls = listOf("foto"), openingHours = "8h",
        isAccessible = true, lastUpdatedAt = 123L, professorNames = listOf("José")
    )
    private var response: suspend (CatalogVersionDto?) -> RemoteCatalog? = { error("Sem conexão") }
    private val repository by lazy {
        PoiRepositoryImpl(dao, InitialCatalog(dao), preferences) {
            object : PoiRemoteDataSource {
                override suspend fun fetchIfChanged(localRevision: CatalogVersionDto?) = response(localRevision)
            }
        }
    }

    @After
    fun close() {
        runBlocking { job.cancelAndJoin() }
        db.close()
    }

    @Test
    fun koinResolvesDomainWithoutRemoteAccess() = runBlocking {
        val graph = GlobalContext.get()
        assertSame(graph.get<PoiRepository>(), graph.get<PoiRepository>())
        assertTrue(graph.get<GetPoisUseCase>()().first().isNotEmpty())
    }

    @Test
    fun firstUseAndNetworkFailureKeepBundledData() = runBlocking {
        val initial = repository.observePois().first()
        assertEquals(6, initial.size)
        assertEquals("p0-008", repository.searchPois("RU").first().single().vectorId)
        assertTrue(repository.syncWithRemote().isFailure)
        assertEquals(initial, repository.observePois().first())
        assertNull(dao.revision())
        assertNull(repository.getLastSyncTimestamp())
    }

    @Test
    fun replacesSnapshotAndRecordsUnchangedCheck() = runBlocking {
        response = { assertNull(it); RemoteCatalog(revision, listOf(room)) }
        repository.syncWithRemote().getOrThrow()
        val poi = repository.searchPois("jose").first().single()
        assertEquals(Category.SALA_PROFESSORES, poi.category)
        assertEquals(room.vectorId, poi.vectorId)
        assertEquals(room.photoUrls, poi.photoUrls)
        assertEquals(poi, repository.observePoiById(room.id).first())
        assertEquals(listOf(poi), repository.observePois().first())
        preferences.recordSuccessfulSync(1L)
        response = { assertEquals(revision, it); null }
        repository.syncWithRemote().getOrThrow()
        assertTrue(repository.getLastSyncTimestamp()!! > 1L)
        assertEquals(poi, repository.observePois().first().single())
    }

    @Test
    fun publishedEmptyCatalogDoesNotRestoreSeed() = runBlocking {
        response = { RemoteCatalog(revision, emptyList()) }
        repository.syncWithRemote().getOrThrow()
        InitialCatalog(dao).ensureLoaded()
        assertTrue(repository.observePois().first().isEmpty())
        assertEquals(3L, dao.revision()!!.version)
    }

    @Test
    fun rejectedSnapshotsPreserveDataRevisionAndTime() = runBlocking {
        response = { RemoteCatalog(revision, listOf(room)) }
        repository.syncWithRemote().getOrThrow()
        val time = repository.getLastSyncTimestamp()
        val current = repository.observePois().first()
        val next = revision.copy(version = 4)
        response = { RemoteCatalog(next, listOf(room.copy(category = "INVALIDA"))) }
        assertTrue(repository.syncWithRemote().isFailure)
        response = { RemoteCatalog(next.copy(mapVersion = 2), emptyList()) }
        assertTrue(repository.syncWithRemote().isFailure)
        db.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_insert BEFORE INSERT ON pois BEGIN SELECT RAISE(ABORT, 'test'); END"
        )
        response = { RemoteCatalog(next, listOf(room.copy(id = "outra"))) }
        assertTrue(repository.syncWithRemote().isFailure)
        assertEquals(current, repository.observePois().first())
        assertEquals(3L, dao.revision()!!.version)
        assertEquals(time, repository.getLastSyncTimestamp())
    }

    @Test
    fun concurrentAutomaticChecksShareOneDownloadAndManualCheckStillRuns() = runBlocking {
        var calls = 0
        response = { local ->
            calls++
            if (local == null) RemoteCatalog(revision, listOf(room)) else null
        }
        val first = async { repository.syncWithRemote(automatic = true) }
        val second = async { repository.syncWithRemote(automatic = true) }
        first.await().getOrThrow()
        second.await().getOrThrow()
        assertEquals(1, calls)
        repository.syncWithRemote().getOrThrow()
        assertEquals(2, calls)
        preferences.recordSuccessfulSync(1L)
        repository.syncWithRemote(automatic = true).getOrThrow()
        assertEquals(3, calls)
    }

    @Test
    fun automaticCheckCanRetryAfterFailure() = runBlocking {
        assertTrue(repository.syncWithRemote(automatic = true).isFailure)
        assertNull(repository.getLastSyncTimestamp())
        response = { RemoteCatalog(revision, listOf(room)) }
        repository.syncWithRemote(automatic = true).getOrThrow()
        assertEquals(3L, dao.revision()!!.version)
    }

    @Test(expected = CancellationException::class)
    fun cancellationIsPropagated() {
        response = { throw CancellationException() }
        runBlocking { repository.syncWithRemote() }
    }
}
