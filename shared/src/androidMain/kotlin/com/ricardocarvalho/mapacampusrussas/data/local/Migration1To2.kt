package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE pois_new (
                id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, block TEXT NOT NULL,
                category TEXT NOT NULL, description TEXT NOT NULL, latitude REAL,
                longitude REAL, photoUrls TEXT NOT NULL, openingHours TEXT NOT NULL,
                floor INTEGER, isAccessible INTEGER NOT NULL, lastUpdatedAt INTEGER NOT NULL,
                vectorId TEXT, unit TEXT, aliases TEXT NOT NULL, professorNames TEXT NOT NULL
            )
            """.trimIndent()
        )
        // As categorias antigas não identificam o tipo de sala ou de veículo.
        db.execSQL(
            """
            INSERT INTO pois_new (
                id, name, block, category, description, latitude, longitude, photoUrls,
                openingHours, floor, isAccessible, lastUpdatedAt, aliases, professorNames
            )
            SELECT id, name, block,
                CASE WHEN category IN ('BLOCO_DIDATICO', 'ESTACIONAMENTO')
                    THEN 'OUTRO' ELSE category END,
                description, latitude, longitude, photoUrls, openingHours, floor,
                isAccessible, lastUpdatedAt, '[]', '[]'
            FROM pois
            """.trimIndent()
        )
        db.execSQL("DROP TABLE pois")
        db.execSQL("ALTER TABLE pois_new RENAME TO pois")
    }
}
