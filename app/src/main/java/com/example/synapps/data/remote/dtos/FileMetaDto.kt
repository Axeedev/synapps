package com.example.synapps.data.remote.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class FileMetaDto (
    val id: String,
    @SerialName("s3_key")
    val s3Key : String,
    @SerialName("filename")
    val fileName: String,
    @SerialName("mimetype")
    val mimeType: String,
    val size: Int = 0
)