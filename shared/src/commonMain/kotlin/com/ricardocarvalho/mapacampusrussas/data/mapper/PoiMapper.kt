package com.ricardocarvalho.mapacampusrussas.data.mapper

import com.ricardocarvalho.mapacampusrussas.data.local.PoiEntity
import com.ricardocarvalho.mapacampusrussas.data.remote.PoiDto
import com.ricardocarvalho.mapacampusrussas.domain.model.Category
import com.ricardocarvalho.mapacampusrussas.domain.model.Poi

internal fun PoiDto.toEntity(): PoiEntity {
    require(id.isNotBlank() && name.isNotBlank() && vectorId.isNotBlank())
    require(floor == null || floor == 0 || floor == 1)
    require((latitude == null) == (longitude == null))
    require(latitude == null || latitude in -90.0..90.0)
    require(longitude == null || longitude in -180.0..180.0)
    return PoiEntity(
        id = id, name = name, block = block, category = Category.valueOf(category),
        description = description, latitude = latitude, longitude = longitude,
        photoUrls = photoUrls, openingHours = openingHours, floor = floor,
        isAccessible = isAccessible, lastUpdatedAt = lastUpdatedAt,
        vectorId = vectorId, unit = unit, aliases = aliases, professorNames = professorNames
    )
}

internal fun PoiEntity.toDomain() = Poi(
    id = id, name = name, block = block, category = category,
    description = description, latitude = latitude, longitude = longitude,
    photoUrls = photoUrls, openingHours = openingHours, floor = floor,
    isAccessible = isAccessible, lastUpdatedAt = lastUpdatedAt,
    vectorId = vectorId, unit = unit, aliases = aliases, professorNames = professorNames
)
