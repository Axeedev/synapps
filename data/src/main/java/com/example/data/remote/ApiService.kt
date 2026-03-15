package com.example.data.remote

import com.example.data.remote.books.BookResponseDto
import com.example.data.remote.dtos.BooksResponse
import com.example.data.remote.dtos.FilesResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @GET("books")
    suspend fun getBooks() : BooksResponse

    @Multipart
    @POST("uploads")
    suspend fun uploadFile(
        @Part files: List<MultipartBody.Part>,
    ): Response<FilesResponse>

    @GET("books/{book_id}")
    suspend fun getCardsOfBook(
        @Path("book_id") bookId: String
    ) : Response<BookResponseDto>
}