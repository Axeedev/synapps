package com.example.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CardDto(
    @SerialName("id")
    val id: String,
    @SerialName("content")
    val content: String?,
    @SerialName("tags")
    val tags: List<TagDto>
)
