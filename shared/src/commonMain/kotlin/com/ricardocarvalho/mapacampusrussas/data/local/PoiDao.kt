package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Consultas reativas e gravação do catálogo local. */
@Dao
abstract class PoiDao {
    @Query("SELECT * FROM pois ORDER BY name COLLATE NOCASE, id")
    abstract fun observePois(): Flow<List<PoiEntity>>

    @Query("SELECT * FROM pois WHERE id = :id")
    abstract fun observePoiById(id: String): Flow<PoiEntity?>

    fun searchPois(query: String): Flow<List<PoiEntity>> {
        val term = query.trim().normalized()
        if (term.isEmpty()) return observePois()
        // No catálogo pequeno, normalizar em Kotlin evita as limitações de lower() do SQLite.
        return observePois().map { pois ->
            pois.filter { poi ->
                val fields = listOfNotNull(poi.name, poi.block, poi.unit, poi.category.displayName)
                (fields + poi.aliases + poi.professorNames).any { term in it.normalized() }
            }
        }
    }

    @Query("SELECT * FROM catalog_revision WHERE id = 1")
    abstract suspend fun revision(): CatalogRevision?

    @Query("SELECT NOT EXISTS(SELECT 1 FROM pois) AND NOT EXISTS(SELECT 1 FROM catalog_revision)")
    abstract suspend fun needsInitialCatalog(): Boolean

    @Transaction
    open suspend fun seedIfEmpty(pois: List<PoiEntity>) {
        if (needsInitialCatalog()) upsertAll(pois)
    }

    @Query("DELETE FROM pois")
    protected abstract suspend fun clearPois()

    @Upsert
    protected abstract suspend fun saveRevision(revision: CatalogRevision)

    /** A API retorna uma fotografia completa, inclusive quando não há locais publicados. */
    @Transaction
    open suspend fun replaceCatalog(pois: List<PoiEntity>, revision: CatalogRevision) {
        clearPois()
        upsertAll(pois)
        saveRevision(revision)
    }

    @Upsert
    abstract suspend fun upsertAll(pois: List<PoiEntity>)
}

internal expect fun String.normalized(): String
