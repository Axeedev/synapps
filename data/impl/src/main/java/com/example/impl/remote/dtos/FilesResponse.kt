package com.example.impl.remote.dtos

import kotlinx.serialization.Serializable

@Serializable
data class FilesResponse(
    val files: List<FileMetaDto>
)
