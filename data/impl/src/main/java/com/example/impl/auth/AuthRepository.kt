package com.example.impl.auth

import android.util.Log
import com.example.impl.remote.AuthApiService
import com.example.impl.remote.tokens.LoginRequestDto
import com.example.impl.remote.tokens.RefreshDto
import com.example.impl.remote.tokens.TokenManager
import com.example.impl.remote.tokens.TokenResponseDto
import java.lang.System
import javax.inject.Inject


class AuthRepository @Inject constructor(
    private val api: AuthApiService,
    private val tokenManager: TokenManager,
    private val deviceIdProvider: DeviceIdProvider
) {

    suspend fun ensureAuth(){
        val token = tokenManager.getAccessWithDuration().token

        Log.d("AuthRepository", "token: $token")

        if (token == null) {
            login(
                LoginRequestDto(deviceId = deviceIdProvider.getDeviceId())
            ).also {
                Log.d("AuthRepository", "$it")
            }
        }
    }

    suspend fun login(request: LoginRequestDto): ApiResult<Unit> {
        Log.d("AuthRepository", "login")
        return when (val result = safeApiCall {
            api.login(request)
        }) {

            is ApiResult.Success -> {
                Log.d("AuthRepository", result.data.accessToken)
                Log.d("AuthRepository", result.data.refreshToken)
                tokenManager.saveTokens(
                    access = result.data.accessToken,
                    refresh = result.data.refreshToken,
                    refreshDuration = System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000,
                    accessDuration = System.currentTimeMillis() + 10 * 60 * 60 * 1000
                )
                ApiResult.Success(Unit)
            }

            is ApiResult.Error -> result
            is ApiResult.NetworkError -> result
        }
    }

    suspend fun refresh(): ApiResult<TokenResponseDto> {
        val refreshToken = tokenManager.getRefreshWithDuration().refreshToken
            ?: return ApiResult.Error(null, "No refresh token")

        return safeApiCall {
            api.refreshToken(RefreshDto(refreshToken))
        }
    }
}