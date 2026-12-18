package com.ricardocarvalho.mapacampusrussas.domain.usecase

import com.ricardocarvalho.mapacampusrussas.domain.PoiRepository
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import com.ricardocarvalho.mapacampusrussas.domain.model.Poi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PoiUseCasesTest {
    private val library = Poi(
        id = "bib",
        name = "Biblioteca",
        block = "A",
        category = Category.BIBLIOTECA,
        description = "",
        latitude = 0.0,
        longitude = 0.0,
        photoUrls = emptyList(),
        openingHours = "",
        lastUpdatedAt = 0L
    )
    private val lab = library.copy(id = "lab", name = "Laboratório 1", category = Category.LABORATORIO)
    private val catalog = listOf(library, lab)
    private val repository = FakePoiRepository(flowOf(catalog))
    private val search = SearchPoiUseCase(repository)

    @Test
    fun `busca vazia retorna o catalogo sem aplicar filtro`() = runBlocking {
        assertEquals(catalog, search("").first())
        assertNull(repository.lastQuery)
    }

    @Test
    fun `busca apenas com espacos retorna o catalogo sem aplicar filtro`() = runBlocking {
        assertEquals(catalog, search("  \t ").first())
        assertNull(repository.lastQuery)
    }

    @Test
    fun `busca encaminha o texto e retorna apenas os resultados do repositorio`() = runBlocking {
        repository.matches = listOf(lab)
        assertEquals(listOf(lab), search("Laboratório").first())
        assertEquals("Laboratório", repository.lastQuery)
    }

    @Test
    fun `busca remove espacos externos e preserva os internos`() = runBlocking {
        search("  Laboratório 1  ").first()
        assertEquals("Laboratório 1", repository.lastQuery)
    }

    @Test
    fun `busca sem correspondencia preserva a lista vazia`() = runBlocking {
        assertTrue(search("Auditório").first().isEmpty())
    }

    @Test
    fun `catalogo propaga novas emissoes na ordem recebida`() = runBlocking {
        repository.pois = flowOf(emptyList(), catalog)
        val getPois = GetPoisUseCase(repository)
        assertEquals(listOf(emptyList(), catalog), getPois().toList())
    }

    @Test
    fun `detalhes acompanham atualizacao e remocao do ponto selecionado`() = runBlocking {
        val updated = lab.copy(floor = 1)
        repository.pois = flowOf(catalog, listOf(library, updated), listOf(library))
        val observe = ObservePoiByIdUseCase(repository)
        assertEquals(listOf(lab, updated, null), observe(lab.id).toList())
    }

    @Test
    fun `id desconhecido retorna null`() = runBlocking {
        val observe = ObservePoiByIdUseCase(repository)
        assertNull(observe("inexistente").first())
    }

    @Test
    fun `sincronizacao bem sucedida retorna sucesso`() = runBlocking {
        val sync = SyncPoiDataUseCase(repository)
        assertTrue(sync().isSuccess)
        assertEquals(1, repository.syncCalls)
    }

    @Test
    fun `falha de sincronizacao preserva o erro original`() = runBlocking {
        val cause = IOException("Sem conexão")
        repository.syncResult = Result.failure(cause)
        val sync = SyncPoiDataUseCase(repository)
        assertSame(cause, sync().exceptionOrNull())
    }
}

private class FakePoiRepository(var pois: Flow<List<Poi>>) : PoiRepository {
    var lastQuery: String? = null
    var matches = emptyList<Poi>()
    var syncResult = Result.success(Unit)
    var syncCalls = 0

    override fun observePois() = pois

    override fun observePoiById(id: String) = pois.map { items ->
        items.firstOrNull { it.id == id }
    }

    override fun searchPois(query: String): Flow<List<Poi>> {
        lastQuery = query
        return flowOf(matches)
    }

    override suspend fun syncWithRemote(): Result<Unit> {
        syncCalls++
        return syncResult
    }

    override suspend fun getLastSyncTimestamp(): Long? = null
}
