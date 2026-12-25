package com.ricardocarvalho.mapacampusrussas.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class PoiRemoteDataSourceTest {
    private val revision = """[{"version":2,"map_version":1,"singleton":true}]"""
    private val poi = """[{
        "id":"a","vector_id":"p0-008","name":"Restaurante Universitário",
        "category":"RESTAURANTE_UNIVERSITARIO","unit":null,"block":"","floor":null,
        "aliases":["RU"],"description":"","photo_urls":[],"opening_hours":"",
        "is_accessible":true,"latitude":null,"longitude":null,
        "last_updated_at":1800000000123,"professor_names":[]
    }]"""

    @Test
    fun skipsUnchangedCatalog() = runTest {
        var requests = 0
        withSource({ request ->
            requests++
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/rest/v1/catalog_version", request.url.encodedPath)
            respond(revision)
        }) {
            assertNull(it.fetchIfChanged(CatalogVersionDto(2, 1)))
            assertEquals(1, requests)
        }
    }

    @Test
    fun followsServerPageLimitAndDecodesPublishedFields() = runTest {
        val offsets = mutableListOf<String>()
        withSource({ request ->
            assertEquals(HttpMethod.Get, request.method)
            if (request.url.encodedPath == "/rest/v1/catalog_version") {
                respond(revision)
            } else {
                assertEquals("/rest/v1/poi_view", request.url.encodedPath)
                val offset = checkNotNull(request.url.parameters["offset"])
                offsets.add(offset)
                val body = if (offset == "0") poi else poi.replace("\"a\"", "\"b\"")
                    .replace("p0-008", "p0-013").replace("\"floor\":null", "\"floor\":1")
                    .replace("\"professor_names\":[]", "\"professor_names\":[\"Ana\"]")
                respond(body, headers = headersOf(HttpHeaders.ContentRange, "$offset-$offset/2"))
            }
        }) {
            val catalog = checkNotNull(it.fetchIfChanged(CatalogVersionDto(1, 1)))
            assertEquals(listOf("0", "1"), offsets.toList())
            assertEquals(CatalogVersionDto(2, 1), catalog.revision)
            val (first, second) = catalog.pois
            assertNull(first.floor)
            assertNull(first.latitude)
            assertEquals(listOf("RU"), first.aliases)
            assertEquals(1800000000123L, first.lastUpdatedAt)
            assertEquals(1, second.floor)
            assertEquals(listOf("Ana"), second.professorNames)
        }
    }

    @Test
    fun rejectsConcurrentUpdate() = runTest {
        var reads = 0
        withSource({ request ->
            if (request.url.encodedPath.endsWith("catalog_version")) {
                respond(if (reads++ == 0) revision else revision.replace("2", "3"))
            } else {
                respond(poi, headers = headersOf(HttpHeaders.ContentRange, "0-0/1"))
            }
        }) { source ->
            assertFailsWith<IllegalStateException> { source.fetchIfChanged(null) }
        }
    }

    @Test
    fun rejectsTruncatedPage() = runTest {
        withSource({ request ->
            if (request.url.encodedPath.endsWith("catalog_version")) respond(revision)
            else respond("[]", headers = headersOf(HttpHeaders.ContentRange, "*/2"))
        }) { source ->
            assertFailsWith<IllegalStateException> { source.fetchIfChanged(null) }
        }
    }

    @Test
    fun malformedPayloadIsNotAnEmptyCatalog() = runTest {
        withSource({ request ->
            if (request.url.encodedPath.endsWith("catalog_version")) respond(revision)
            else respond("[{}]", headers = headersOf(HttpHeaders.ContentRange, "0-0/1"))
        }) { source ->
            assertFailsWith<SerializationException> { source.fetchIfChanged(null) }
        }
    }

    @Test
    fun temporaryServerErrorsCanBeRetried() = runTest {
        withSource({ respond("""{"message":"indisponível","code":"503"}""", HttpStatusCode.ServiceUnavailable) }) {
            assertFailsWith<TemporaryCatalogException> { it.fetchIfChanged(null) }
        }
    }

    private suspend fun withSource(
        handler: MockRequestHandler,
        test: suspend (PoiRemoteDataSource) -> Unit
    ) {
        val engine = MockEngine(handler)
        val client = createSupabaseClient("https://test.supabase.co", "test") {
            httpEngine = engine
            defaultLogLevel = LogLevel.NONE
            install(Postgrest)
        }
        try {
            test(SupabasePoiRemoteDataSource(client))
        } finally {
            client.close()
            engine.close()
        }
    }
}
