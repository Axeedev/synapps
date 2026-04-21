package com.example.impl.background

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.impl.auth.AuthRepository
import com.example.impl.mappers.toEntity
import com.example.impl.local.BooksDao
import com.example.impl.local.dbmodels.BookEntity
import com.example.impl.remote.ApiService
import com.example.impl.remote.books.BookStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.collections.map


@HiltWorker
class ExtractCardFromBookWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,
    private val authRepository: AuthRepository,
    private val dao: BooksDao,
    private val notificationsHelper: NotificationsHelper

) : CoroutineWorker(context, workerParameters){

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                authRepository.ensureAuth()
                val id = inputData.getString(BOOK_ID) ?: return@withContext Result.failure()
                val bookResponse = apiService.getCardsOfBook(bookId = id)
                if (bookResponse.isSuccessful){
                    val responseBody = bookResponse.body() ?: return@withContext Result.failure()
                    responseBody.let {bookResponseBody ->
                        when ( val status = bookResponseBody.status) {
                            BookStatus.IN_PROGRESS -> return@withContext Result.retry()
                            BookStatus.DONE -> {
                                val book = BookEntity(
                                    bookId = id,
                                    title = bookResponseBody.title ?: "null title",
                                    editionNumber = bookResponseBody.editionNumber ?: 0,
                                    year = bookResponseBody.year ?: 0,
                                    publisher = bookResponseBody.publisher ?: "null publisher",
                                    authors = "authors" ,
                                    genres = "genres",
                                    coverUrl = bookResponseBody.coverUrl
                                )
                                dao.insertBook(book)
                                responseBody.cards?.let { cards ->
                                    dao.insertCards(
                                        cards.map { it.toEntity(id) }
                                    )
                                    notificationsHelper.showNewCardsNotification(cards.size)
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
