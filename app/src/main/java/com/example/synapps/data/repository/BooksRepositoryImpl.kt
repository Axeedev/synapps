package com.example.synapps.data.repository

import android.net.Uri
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.synapps.data.background.UploadFileWorker
import com.example.synapps.data.local.BooksDao
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardEntity
import com.example.synapps.data.mappers.toBook
import com.example.synapps.data.mappers.toBookEntity
import com.example.synapps.data.mappers.toCard
import com.example.synapps.data.mappers.toEntity
import com.example.synapps.data.remote.ApiService
import com.example.synapps.data.remote.dtos.BookInfoDto
import com.example.synapps.data.remote.dtos.BooksResponse
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BooksRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val dao: BooksDao,
    private val workManager: WorkManager
) : BooksRepository {
    override fun getBooks(): Flow<List<Book>> {
        return dao.getAllBooks().map { list ->
            list.map {
                it.toBook()
            }
        }
    }

    override suspend fun changeFavouriteState(cardId: String, isFavourite: Boolean) {
        dao.changeFavouriteState(cardId, !isFavourite)
    }

    override fun getFavouriteCards(): Flow<List<Card>> {
        return dao.getFavouriteCards().map { list ->
            list.map {
                it.toCard()
            }
        }
    }

    override fun getCardsByTopics(topics: List<String>): Flow<List<Card>> {
        return dao.getFavouriteCardsByTopics(topics).map { list ->
            list.map {
                it.toCard()
            }
        }
    }

    override fun getCardsOfBook(bookId: String): Flow<List<Card>> {
        return dao.getCardsOfBook(bookId).map { list ->
            list.map {
                it.toCard().also {
                    Log.d("CardsViewModel", it.toString())
                }
            }
        }
    }

    private suspend fun loadBookWithCards() {
        val response = api.getBooksWithCards()
        val cards = getMappedCards(response)
        val booksResponse = api.getBooks()
        val books = getMappedBooks(booksResponse)
        dao.insertBooks(books)
        dao.insertCards(cards)
    }

    private fun getMappedCards(response: BookInfoDto): List<CardEntity> {
        val bookId = response.id
        return response.cards.map {
            it.toEntity(bookId)
        }
    }

    private fun getMappedBooks(response: BooksResponse): List<BookEntity> {
        return response.books.map {
            it.toBookEntity()
        }
    }

    override fun searchCardsByQuery(query: String): Flow<List<Card>> {
        return dao.searchFavouriteCards(query).map {list ->
            list.map {
                it.toCard()
            }
        }

    }

    override fun getCardsByQueryAndTopics(
        query: String,
        topics: List<String>
    ): Flow<List<Card>> {
        return dao.getFavouriteCardsByQueryAndTopics(query, topics).map {list ->
            list.map {
                it.toCard()
            }

        }
    }

    override suspend fun uploadPdfFile(uri: Uri) {
        val request = OneTimeWorkRequestBuilder<UploadFileWorker>()
            .setInputData(
                workDataOf(
                    PDF_URI_KEY to uri.toString()
                )
            )
            .build()
        workManager.enqueueUniqueWork(
            uniqueWorkName = "Upload file",
            existingWorkPolicy = ExistingWorkPolicy.KEEP,
            request = request
        )
    }

    override suspend fun updateBooksAndCards() {
        loadBookWithCards()
    }
    companion object{
        const val PDF_URI_KEY = "pdf_uri"
    }
}