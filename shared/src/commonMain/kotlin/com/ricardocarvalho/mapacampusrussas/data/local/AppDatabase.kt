package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Banco local do catálogo do campus. */
@Database(entities = [PoiEntity::class], version = 2, exportSchema = true)
@TypeConverters(StringListConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poiDao(): PoiDao
}
