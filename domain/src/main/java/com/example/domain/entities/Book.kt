package com.example.domain.entities

data class Book(
    val id: String,
    val title: String,
    val editionNumber: Int,
    val year: Int,
    val publisher: String,
    val authors: String,
    val genres: String,
    val coverUrl: String?,
    val favCount: Int = 0
)
