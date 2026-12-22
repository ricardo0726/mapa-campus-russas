package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.Normalizer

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

    @Upsert
    abstract suspend fun upsertAll(pois: List<PoiEntity>)
}

private val accents = Regex("""\p{M}+""")

private fun String.normalized() =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(accents, "")
