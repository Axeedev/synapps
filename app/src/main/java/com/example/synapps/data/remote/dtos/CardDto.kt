package com.example.synapps.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CardDto(
    @SerialName("id")
    val id: String,
    @SerialName("type")
    val type: String,
    @SerialName("context")
    val context: String,
    @SerialName("references")
    val references: ReferenceDto,
    @SerialName("tags")
    val tags: List<TagDto>
)
