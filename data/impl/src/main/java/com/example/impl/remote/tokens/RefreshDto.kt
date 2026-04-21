package com.example.impl.remote.tokens

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RefreshDto(
    @SerialName("refresh_token")
    val refreshToken: String
)