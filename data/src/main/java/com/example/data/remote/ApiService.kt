package com.example.data.remote

import com.example.data.remote.dtos.BookInfoDto
import com.example.data.remote.dtos.BooksResponse
import com.example.data.remote.dtos.FilesResponse
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @GET("books/58f4b32c-ec8d-45f9-823f-89afae30c91a")
    suspend fun getBooksWithCards() : BookInfoDto

    @GET("books")
    suspend fun getBooks() : BooksResponse

    @Multipart
    @POST("uploads")
    suspend fun uploadFile(
        @Part files: List<MultipartBody.Part>,
    ): FilesResponse
}