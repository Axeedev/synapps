package com.example.domain.repository

sealed class Resource<out T> {

    data object Loading : Resource<Nothing>()

    data class Error(val message: String, val exception: Throwable): Resource<Nothing>()

    data class Success<T>(val data: T) : Resource<T>()

}