package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Banco local do catálogo do campus. */
@Database(
    entities = [PoiEntity::class, CatalogRevision::class],
    version = 3,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 2, to = 3)]
)
@TypeConverters(StringListConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poiDao(): PoiDao
}
