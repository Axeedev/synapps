package com.example.synapps.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class BookInfoDto(
    @SerialName("id")
    val id: String,
    @SerialName("title")
    val title: String,
    @SerialName("edition_number")
    val editionNumber: Int,
    @SerialName("year")
    val year: Int,
    @SerialName("publisher")
    val publisher: String,
    @SerialName("language")
    val language: String,
    @SerialName("pages")
    val pages: Int,
    @SerialName("cards")
    val cards: List<CardDto>,
    @SerialName("authors_books")
    val authors: List<AuthorDto>,
    @SerialName("genres_books")
    val genres: List<GenreDto>
)
