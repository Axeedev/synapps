package com.example.synapps.domain.entities

data class Card(
    val id: String,
    val type: String,
    val context: String,
    val bookTitle: String,
    val author: String,
    val references: Reference,
    val isFavourite: Boolean
)
