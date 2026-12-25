package com.ricardocarvalho.mapacampusrussas.data.repository

import com.ricardocarvalho.mapacampusrussas.data.local.CatalogRevision
import com.ricardocarvalho.mapacampusrussas.data.local.InitialCatalog
import com.ricardocarvalho.mapacampusrussas.data.local.PoiDao
import com.ricardocarvalho.mapacampusrussas.data.local.SyncPreferences
import com.ricardocarvalho.mapacampusrussas.data.mapper.toDomain
import com.ricardocarvalho.mapacampusrussas.data.mapper.toEntity
import com.ricardocarvalho.mapacampusrussas.data.remote.CatalogVersionDto
import com.ricardocarvalho.mapacampusrussas.data.remote.PoiRemoteDataSource
import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository
import com.ricardocarvalho.mapacampusrussas.domain.SyncPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock

class PoiRepositoryImpl(
    private val dao: PoiDao,
    private val initial: InitialCatalog,
    private val preferences: SyncPreferences,
    private val remote: () -> PoiRemoteDataSource
) : PoiRepository {
    private val syncLock = Mutex()

    override fun observePois() = dao.observePois()
        .onStart { initial.ensureLoaded() }
        .map { rows -> rows.map { it.toDomain() } }

    override fun observePoiById(id: String) = dao.observePoiById(id)
        .onStart { initial.ensureLoaded() }
        .map { it?.toDomain() }

    override fun searchPois(query: String) = dao.searchPois(query)
        .onStart { initial.ensureLoaded() }
        .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getLastSyncTimestamp() = preferences.getLastSyncTimestamp()

    override suspend fun syncWithRemote(automatic: Boolean): Result<Unit> = syncLock.withLock {
        try {
            initial.ensureLoaded()
            val local = dao.revision()?.let { CatalogVersionDto(it.version, it.mapVersion) }
            // Reavaliar dentro do bloqueio: outro pedido pode ter concluído enquanto esperávamos.
            if (automatic && local != null &&
                !SyncPolicy.isDue(getLastSyncTimestamp(), Clock.System.now().toEpochMilliseconds())
            ) return@withLock Result.success(Unit)

            val catalog = remote().fetchIfChanged(local)
            if (catalog != null) {
                val revision = catalog.revision
                check(revision.mapVersion == 1) { "O catálogo requer outra versão das plantas" }
                val rows = catalog.pois.map { it.toEntity() }
                dao.replaceCatalog(rows, CatalogRevision(revision.version, revision.mapVersion))
            }
            preferences.recordSuccessfulSync(Clock.System.now().toEpochMilliseconds())
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Result.failure(failure)
        }
    }
}
