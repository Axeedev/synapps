package com.example.impl.remote

import com.example.impl.remote.books.BookResponseDto
import com.example.impl.remote.dtos.FilesResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @Multipart
    @POST("uploads")
    suspend fun uploadFile(
        @Part files: List<MultipartBody.Part>,
        @Query("target_language") targetLanguage: String? = "ru",
        @Query("studyMode") studyMode: Boolean = false
    ): Response<FilesResponse>

    @GET("books/{book_id}")
    suspend fun getCardsOfBook(
        @Path("book_id") bookId: String
    ) : Response<BookResponseDto>
}