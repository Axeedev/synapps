package com.example.synapps.data.remote

import com.example.synapps.data.remote.dtos.BookInfoDto
import com.example.synapps.data.remote.dtos.BooksResponse
import retrofit2.http.GET

interface ApiService {

    @GET("books/58f4b32c-ec8d-45f9-823f-89afae30c91a")
    suspend fun getBooksWithCards() : BookInfoDto

    @GET("books")
    suspend fun getBooks() : BooksResponse
}