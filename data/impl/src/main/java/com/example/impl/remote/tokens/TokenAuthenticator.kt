package com.example.impl.remote.tokens


import android.util.Log
import com.example.impl.remote.AuthApiService
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApi: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {

        if (responseCount(response) >= 2) {
            return null
        }

        val newTokens = runBlocking {
            try {
                val refreshTokenWithDuration = tokenManager.getRefreshWithDuration()
                Log.d("TokenAuthenticator", "$refreshTokenWithDuration")

                when{
                    refreshTokenWithDuration.refreshToken == null -> {
                        return@runBlocking null
                    }
                    refreshTokenWithDuration.expiresAt == null ->{
                        return@runBlocking null
                    }
                    System.currentTimeMillis() > refreshTokenWithDuration.expiresAt ->{
                        return@runBlocking null
                    }
                    else ->{
                        Log.d("TokenAuthenticator", "here")
                        return@runBlocking authApi.refreshToken(RefreshDto(refreshTokenWithDuration.refreshToken)).body()
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        return if (newTokens != null) {
            runBlocking {
                tokenManager.saveTokens(
                    access = newTokens.accessToken,
                    refresh = newTokens.refreshToken,
                    refreshDuration = System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000,
                    accessDuration = System.currentTimeMillis() + 10 * 60 * 60 * 1000
                )
            }
            response.request.newBuilder()
                .header("Authorization", "Bearer ${newTokens.accessToken}")
                .build()
        } else {
            runBlocking {
                tokenManager.clear()
            }
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var res = response.priorResponse
        while (res != null) {
            count++
            res = res.priorResponse
        }
        return count
    }
}