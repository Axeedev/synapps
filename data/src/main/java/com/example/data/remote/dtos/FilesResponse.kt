package com.example.data.remote.dtos

import kotlinx.serialization.Serializable

@Serializable
data class FilesResponse(
    val files: List<FileMetaDto>
)
