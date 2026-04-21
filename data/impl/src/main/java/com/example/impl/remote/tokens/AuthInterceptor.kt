package com.example.impl.remote.tokens

import android.util.Log
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        Log.d("AuthInterceptor", "intercept")

        val accessToken = runBlocking {
            tokenManager.getAccessWithDuration()
        }

        Log.d("AuthInterceptor", "$accessToken")

        val newRequest = originalRequest.newBuilder().apply {
            accessToken.token?.let {
                header("Authorization", "Bearer $it")
            }
        }.build()

        return chain.proceed(newRequest)
    }
}