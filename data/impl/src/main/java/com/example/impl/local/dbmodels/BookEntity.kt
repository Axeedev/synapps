package com.example.impl.local.dbmodels

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "books"
)
data class BookEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val editionNumber: Int,
    val year: Int,
    val publisher: String,
    val authors: String,
    val genres: String,
    val coverUrl: String?
)
