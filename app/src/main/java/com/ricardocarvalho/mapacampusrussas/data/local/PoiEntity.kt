package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Registro local identificado pelo mesmo ID usado no catálogo remoto. */
@Entity(tableName = "pois")
data class PoiEntity(
    @PrimaryKey val id: String,
    val name: String,
    val block: String,
    val category: Category,
    val description: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUrls: List<String>,
    val openingHours: String,
    val floor: Int?,
    val isAccessible: Boolean,
    val lastUpdatedAt: Long,
    val vectorId: String? = null,
    val unit: String? = null,
    val aliases: List<String> = emptyList(),
    val professorNames: List<String> = emptyList()
)

class StringListConverters {
    @TypeConverter
    fun encode(values: List<String>): String = Json.encodeToString(values)

    @TypeConverter
    fun decode(json: String): List<String> = Json.decodeFromString(json)
}
