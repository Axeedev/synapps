package com.example.synapps.data.local.dbmodels

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID


@Entity(
    tableName = "authors"
)
data class AuthorEntity(
    @PrimaryKey val id: String,
    val firstName: String,
    val lastName: String
)
