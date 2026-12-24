package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class MigrationTest {
    @Test
    fun migratesV1WithoutInventingVectorIds() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val file = UUID.randomUUID().toString()
        val schema = instrumentation.context.assets.open(AppDatabase::class.java.name + "/1.json")
            .bufferedReader().use { JSONObject(it.readText()) }
        val sql = schema.getJSONObject("database").getJSONArray("entities")
            .getJSONObject(0).getString("createSql").replace("\${TABLE_NAME}", "pois")
        try {
            context.openOrCreateDatabase(file, 0, null).use { db ->
                db.execSQL(sql)
                for (category in listOf("BIBLIOTECA", "ESTACIONAMENTO", "BLOCO_DIDATICO")) {
                    db.execSQL(
                        """INSERT INTO pois VALUES (?, 'Local', 'A', ?, '', -4.9, -38.0,
                            '["foto"]', '', 1, 1, 123)""",
                        arrayOf(category, category)
                    )
                }
                db.version = 1
            }
            val database = Room.databaseBuilder(context, AppDatabase::class.java, file)
                .addMigrations(MIGRATION_1_2).build()
            try {
                val dao = database.poiDao()
                assertNull(dao.revision())
                InitialCatalog(dao).ensureLoaded()
                val rows = dao.observePois().first().associateBy { it.id }
                assertEquals(3, rows.size)
                assertEquals(Category.BIBLIOTECA, rows.getValue("BIBLIOTECA").category)
                assertEquals(2, rows.values.count { it.category == Category.OUTRO })
                for (row in rows.values) {
                    assertNull(row.vectorId)
                    assertNull(row.unit)
                    assertTrue(row.aliases.isEmpty() && row.professorNames.isEmpty())
                    assertEquals(listOf("foto"), row.photoUrls)
                    assertEquals(-4.9, row.latitude!!, 0.0)
                }
            } finally {
                database.close()
            }
        } finally {
            context.deleteDatabase(file)
        }
    }
}
