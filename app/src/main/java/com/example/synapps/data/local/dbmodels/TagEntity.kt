package com.example.synapps.data.local.dbmodels

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "tags"
)
data class TagEntity(
    @PrimaryKey val id: String,
    val type: String,
    val name: String,
    val description: String
)
