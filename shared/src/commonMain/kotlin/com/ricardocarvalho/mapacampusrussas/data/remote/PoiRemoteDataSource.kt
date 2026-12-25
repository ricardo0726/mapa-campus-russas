package com.ricardocarvalho.mapacampusrussas.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order

/** Erros HTTP temporários que permitem nova tentativa com espera progressiva. */
class TemporaryCatalogException(cause: Throwable) : Exception("Catálogo indisponível", cause)

data class RemoteCatalog(val revision: CatalogVersionDto, val pois: List<PoiDto>)

interface PoiRemoteDataSource {
    /** Retorna null apenas quando a revisão já está disponível localmente. */
    suspend fun fetchIfChanged(localRevision: CatalogVersionDto?): RemoteCatalog?
}

internal class SupabasePoiRemoteDataSource(private val client: SupabaseClient) : PoiRemoteDataSource {
    override suspend fun fetchIfChanged(localRevision: CatalogVersionDto?): RemoteCatalog? = try {
        readCatalog(localRevision)
    } catch (error: RestException) {
        if (error.statusCode in 500..599 || error.statusCode == 408 || error.statusCode == 429) {
            throw TemporaryCatalogException(error)
        }
        throw error
    }

    private suspend fun readCatalog(localRevision: CatalogVersionDto?): RemoteCatalog? {
        val revision = readRevision()
        if (revision == localRevision) return null

        val pois = mutableListOf<PoiDto>()
        var total: Long? = null
        do {
            val offset = pois.size.toLong()
            val response = client.from("poi_view").select {
                order("id", Order.ASCENDING)
                range(offset, offset + PAGE_SIZE - 1)
                count(Count.EXACT)
            }
            val count = checkNotNull(response.countOrNull()) { "Total do catálogo ausente" }
            check(total == null || total == count) { "Total do catálogo mudou durante a leitura" }
            total = count
            val page = response.decodeList<PoiDto>()
            check(page.isNotEmpty() || total == 0L) { "Página incompleta do catálogo" }
            pois.addAll(page)
        } while (pois.size < total)

        check(pois.size.toLong() == total && pois.distinctBy { it.id }.size == pois.size) {
            "Quantidade ou IDs inconsistentes no catálogo"
        }
        // As páginas são requisições independentes. Não misturar duas revisões.
        check(readRevision() == revision) { "Catálogo alterado durante a leitura" }
        return RemoteCatalog(revision, pois)
    }

    private suspend fun readRevision(): CatalogVersionDto =
        client.from("catalog_version").select().decodeList<CatalogVersionDto>().single().also {
            check(it.version > 0 && it.mapVersion > 0) { "Versão inválida do catálogo" }
        }

    private companion object {
        const val PAGE_SIZE = 250L
    }
}
