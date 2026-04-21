package com.example.impl.auth

import retrofit2.Response
import java.io.IOException

suspend fun <T> safeApiCall(
    call: suspend () -> Response<T>
): ApiResult<T> {
    return try {
        val response = call()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error(response.code(), "Empty body")
            }
        } else {
            ApiResult.Error(
                response.code(),
                response.errorBody()?.string()
            )
        }

    } catch (e: IOException) {
        ApiResult.NetworkError
    } catch (e: Exception) {
        ApiResult.Error(null, e.message)
    }
}