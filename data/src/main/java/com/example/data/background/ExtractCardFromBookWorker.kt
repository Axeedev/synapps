package com.example.data.background

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.BooksDao
import com.example.data.local.dbmodels.BookEntity
import com.example.data.mappers.toEntity
import com.example.data.remote.ApiService
import com.example.data.remote.books.BookStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@HiltWorker
class ExtractCardFromBookWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,
    private val dao: BooksDao,

) : CoroutineWorker(context, workerParameters){

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val id = inputData.getString(BOOK_ID) ?: return@withContext Result.failure()
                val bookResponse = apiService.getCardsOfBook(bookId = id)
                if (bookResponse.isSuccessful){
                    val responseBody = bookResponse.body() ?: return@withContext Result.failure()
                    responseBody.let {bookResponseBody ->
                        when (val status = bookResponseBody.status) {
                            BookStatus.IN_PROGRESS -> return@withContext Result.retry()
                            BookStatus.DONE -> {
                                val book = BookEntity(
                                    bookId = id,
                                    title = bookResponseBody.title ?: "null title",
                                    editionNumber = bookResponseBody.editionNumber ?: 0,
                                    year = bookResponseBody.year ?: 0,
                                    publisher = bookResponseBody.publisher ?: "null publisher",
                                    authors = "authors" ,
                                    genres = "genres"
                                )
                                dao.insertBook(book)
                                responseBody.cards?.let { cards ->
                                    dao.insertCards(
                                        cards.map { it.toEntity(id) }
                                    )
                                }
                                Result.success()
                            }
                            else -> {
                                Log.d("STATUS RESULT", "$status")
                                Result.failure()
                            }
                        }
                    }
                    Result.success()
                }else{
                    Result.failure()
                }
            }catch (e: Exception){
                e.printStackTrace()
                Result.failure()
            }
        }
    }

    companion object{
        const val BOOK_ID = "book_id"
    }
}
