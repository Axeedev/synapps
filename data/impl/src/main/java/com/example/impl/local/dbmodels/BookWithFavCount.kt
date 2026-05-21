package com.example.impl.local.dbmodels


data class BookWithFavCount(
    val bookId: String,
    val title: String,
    val editionNumber: Int,
    val year: Int,
    val publisher: String,
    val authors: String,
    val genres: String,
    val coverUrl: String?,
    val favouriteCount: Int
)
