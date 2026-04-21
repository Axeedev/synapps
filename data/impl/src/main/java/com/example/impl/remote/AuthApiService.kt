package com.example.impl.remote

import com.example.impl.remote.tokens.LoginRequestDto
import com.example.impl.remote.tokens.RefreshDto
import com.example.impl.remote.tokens.TokenResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(
        @Body loginRequestDto: LoginRequestDto
    ) : Response<TokenResponseDto>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body refreshDto: RefreshDto
    ) : Response<TokenResponseDto>

}