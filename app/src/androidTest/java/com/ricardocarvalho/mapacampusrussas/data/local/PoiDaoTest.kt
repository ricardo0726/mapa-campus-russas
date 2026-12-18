package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PoiDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: PoiDao
    private val lab = PoiEntity(
        id = "lab", name = "Redes", block = "Bloco A", category = Category.LABORATORIO,
        description = "", latitude = 0.0, longitude = 0.0,
        photoUrls = listOf("https://example.org/a,b.jpg", "https://example.org/c.jpg"),
        openingHours = "", floor = 1, isAccessible = true, lastUpdatedAt = 1L
    )
    private val hall = lab.copy(
        id = "hall", name = "Auditório", block = "Bloco B", category = Category.AUDITORIO,
        floor = null, photoUrls = emptyList()
    )

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.poiDao()
    }

    @After
    fun close() = database.close()

    @Test
    fun readsCatalogInNameOrderWithPhotosAndNullableFloor() = runBlocking {
        dao.upsertAll(listOf(lab, hall))
        assertEquals(listOf(hall, lab), dao.observePois().first())
        assertNull(dao.observePoiById("missing").first())
    }

    @Test
    fun updatesExistingIdWithoutDuplicatingIt() = runBlocking {
        dao.upsertAll(listOf(lab))
        val updated = lab.copy(floor = 0, lastUpdatedAt = 2L)
        dao.upsertAll(listOf(updated))
        assertEquals(updated, dao.observePoiById(lab.id).first())
        assertEquals(listOf(updated), dao.observePois().first())
    }

    @Test
    fun searchesNameBlockAndCategoryLabel() = runBlocking {
        dao.upsertAll(listOf(lab, hall))
        assertEquals(listOf(lab), dao.searchPois("rede").first())
        assertEquals(listOf(hall), dao.searchPois("bloco b").first())
        assertEquals(listOf(lab), dao.searchPois("Laboratório").first())
        assertEquals(emptyList<PoiEntity>(), dao.searchPois("%").first())
    }
}
