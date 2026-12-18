package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import kotlinx.coroutines.flow.Flow

/** Consultas reativas e gravação do catálogo local. */
@Dao
abstract class PoiDao {
    @Query("SELECT * FROM pois ORDER BY name COLLATE NOCASE, id")
    abstract fun observePois(): Flow<List<PoiEntity>>

    @Query("SELECT * FROM pois WHERE id = :id")
    abstract fun observePoiById(id: String): Flow<PoiEntity?>

    fun searchPois(query: String): Flow<List<PoiEntity>> {
        val categories = Category.entries.filter { it.displayName.contains(query, ignoreCase = true) }
        return search(query, categories)
    }

    // instr trata % e _ digitados pelo usuário como caracteres literais.
    @Query("""
        SELECT * FROM pois
        WHERE instr(lower(name), lower(:query)) > 0
           OR instr(lower(block), lower(:query)) > 0
           OR category IN (:categories)
        ORDER BY name COLLATE NOCASE, id
    """)
    protected abstract fun search(query: String, categories: List<Category>): Flow<List<PoiEntity>>

    @Upsert
    abstract suspend fun upsertAll(pois: List<PoiEntity>)
}
