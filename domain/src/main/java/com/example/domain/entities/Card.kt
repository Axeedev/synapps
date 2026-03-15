package com.example.domain.entities

data class Card(
    val id: String,
    val content: String,
    val bookTitle: String,
    val author: String,
    val references: Reference,
    val isFavourite: Boolean
)
