package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Banco local do catálogo do campus. */
@Database(entities = [PoiEntity::class], version = 1, exportSchema = true)
@TypeConverters(PhotoUrlConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poiDao(): PoiDao
}
