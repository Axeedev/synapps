package com.example.impl.remote.tokens

data class AccessTokenWithDuration(
    val token: String?,
    val expiresAt: Long?
)
