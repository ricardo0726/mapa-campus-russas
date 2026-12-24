package com.ricardocarvalho.mapacampusrussas.data.local

import com.ricardocarvalho.mapacampusrussas.data.mapper.toEntity
import com.ricardocarvalho.mapacampusrussas.data.remote.PoiDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import mapacampusrussas.shared.generated.resources.Res

class InitialCatalog(private val dao: PoiDao) {
    suspend fun ensureLoaded() {
        if (!dao.needsInitialCatalog()) return
        val rows = withContext(Dispatchers.Default) {
            val json = Res.readBytes("files/catalog.json").decodeToString()
            Json.decodeFromString<List<PoiDto>>(json).map { it.toEntity() }
        }
        // Uma sincronização pode ter terminado enquanto o arquivo era lido.
        dao.seedIfEmpty(rows)
    }
}
