package com.example.impl.remote.tokens

data class RefreshTokenWithDuration(
    val refreshToken: String?,
    val expiresAt: Long?
)
