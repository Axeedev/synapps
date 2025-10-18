package com.example.synapps.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookDto(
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
    @SerialName("authors")
    val authors: String,
    @SerialName("genres")
    val genres: String
)
