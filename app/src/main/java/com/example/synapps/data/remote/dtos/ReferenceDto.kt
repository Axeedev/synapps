package com.example.synapps.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ReferenceDto(
    @SerialName("pages")
    val pages: List<Int>,
    @SerialName("original_texts")
    val originalTexts: List<String>
)
