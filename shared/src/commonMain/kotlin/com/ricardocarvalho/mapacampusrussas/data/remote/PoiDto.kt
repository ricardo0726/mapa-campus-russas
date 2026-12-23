package com.ricardocarvalho.mapacampusrussas.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Contrato de leitura de poi_view. A categoria chega como texto do PostgreSQL. */
@Serializable
data class PoiDto(
    val id: String,
    @SerialName("vector_id") val vectorId: String,
    val name: String,
    val category: String,
    val unit: String?,
    val block: String,
    val floor: Int?,
    val aliases: List<String>,
    val description: String,
    @SerialName("photo_urls") val photoUrls: List<String>,
    @SerialName("opening_hours") val openingHours: String,
    @SerialName("is_accessible") val isAccessible: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    @SerialName("last_updated_at") val lastUpdatedAt: Long,
    @SerialName("professor_names") val professorNames: List<String>
)

@Serializable
data class CatalogVersionDto(
    val version: Long,
    @SerialName("map_version") val mapVersion: Int
)
