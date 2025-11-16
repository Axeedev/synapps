package com.example.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class BooksResponse(
    @SerialName("books")
    val books: List<BookDto>
)
