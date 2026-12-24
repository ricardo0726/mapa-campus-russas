package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Uma linha por banco. Ausente até a primeira leitura confirmada do servidor. */
@Entity(tableName = "catalog_revision")
data class CatalogRevision(
    val version: Long,
    val mapVersion: Int,
    @PrimaryKey val id: Int = 1
)
