package com.example.synapps.domain.entities

data class BookWithCards(
    val id: String,
    val title: String,
    val editionNumber: Int,
    val year: Int,
    val publisher: String,
    val language: String,
    val pages: Int,
    val cards: List<Card>,
    val authors: List<Author>,
    val genres: List<Genre>
)
