package com.example.impl.remote.books

import com.example.impl.remote.dtos.AuthorDto
import com.example.impl.remote.dtos.CardDto
import com.example.impl.remote.dtos.GenreDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookResponseDto(
    @SerialName("id")
    val id: String,
    @SerialName("filename")
    val fileName: String?,
    @SerialName("processing_status")
    val status: String?,
    @SerialName("total_chapters")
    val totalChapters: Int?,
    @SerialName("title")
    val title: String?,
    @SerialName("edition_number")
    val editionNumber: Int?,
    @SerialName("year")
    val year: Int? = null,
    @SerialName("publisher")
    val publisher: String?,
    @SerialName("language")
    val language: String?,
    @SerialName("pages")
    val pages: Int?,
    @SerialName("cover_url")
    val coverUrl: String?,
    @SerialName("cards")
    val cards: List<CardDto>?,
    @SerialName("authors_books")
    val authorsBooks: List<AuthorDto>?,
    @SerialName("genres_books")
    val genresBooks: List<GenreDto>?
)
