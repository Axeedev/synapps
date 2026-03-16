package com.example.impl.repository

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.domain.entities.Book
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.repository.BooksRepository
import com.example.domain.repository.Resource
import com.example.impl.background.UploadFileWorker
import com.example.impl.local.BooksDao
import com.example.impl.local.dbmodels.BookEntity
import com.example.impl.local.dbmodels.CardCompilationCrossRef
import com.example.impl.local.dbmodels.CardEntity
import com.example.impl.mappers.toBook
import com.example.impl.mappers.toCard
import com.example.impl.mappers.toCompilation
import com.example.impl.mappers.toCompilationEntity
import com.example.impl.mappers.toEntity
import com.example.impl.remote.dtos.BookInfoDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.net.ssl.SSLHandshakeException

class BooksRepositoryImpl @Inject constructor(
    private val dao: BooksDao,
    private val workManager: WorkManager
) : BooksRepository {
    override fun getBooks(): Flow<Resource<List<Book>>> {

        return flow {
            emit(Resource.Loading)
            try {
                val data = dao.getAllBooks().map { list ->
                    list.map {
                        it.toBook()
                    }
                }
                data.collect {
                    emit(Resource.Success(it))
                }
            } catch (e: Exception) {
                emit(Resource.Error(e.message ?: "got empty message", e))
            }
        }
    }

    override suspend fun addCardToFavourites(cardId: String) {
        try {
            dao.addToFavourites(cardId)
        }
        catch (
            e: SQLiteException
        ){

            Log.d("BooksRepositoryImpl", "sql exception: ${e.message}")
        }
    }

    override suspend fun isCardExistsInCompilation(
        cardId: String,
        compilationId: Int
    ): Boolean {
        return dao.isCardExistsInCompilation(cardId,compilationId).also {
            Log.d("isCardExistsInCompilation", "$cardId, $compilationId, $it")
        }
    }

    override suspend fun deleteCardFromFavourites(cardId: String) {
        try {
            dao.deleteFromFavourites(cardId)
        }
        catch (
            e: SQLiteException
        ){

            Log.d("BooksRepositoryImpl", "sql exception: ${e.message}")
        }

    }

    override suspend fun getListOfCompilations() = dao.getListOfCompilations().map { it.toCompilation() }

    override suspend fun getAllCompilations(): Flow<List<Compilation>> {
        return dao.getCompilationsWithSize().map {list ->
            list.map {
                it.toCompilation()
            }
        }
    }

    override suspend fun insertCompilation(compilation: Compilation) {
        dao.insertCompilation(compilation.toCompilationEntity())
    }

    override fun getFavouriteCards(): Flow<Resource<List<Card>>> {
        return flow {
            emit(Resource.Loading)
            try {
                val data = dao.getFavouriteCards().map { list ->
                    list.map {
                        it.toCard()
                    }
                }
                data.collect {
                    emit(Resource.Success(it))
                }
            }catch (e: Exception){
                emit(Resource.Error(e.message ?: "empty message", e))
            }

        }
    }

    override fun getCardsByTopics(topics: List<String>): Flow<List<Card>> {
        return dao.getFavouriteCardsByTopics().map { list ->
            list.map {
                it.toCard()
            }
        }
    }

    override fun getCardsOfBook(bookId: String): Flow<Resource<List<Card>>> {
        return flow{
            emit(Resource.Loading)
            try {
                val data = dao.getCardsOfBook(bookId).map { list ->
                    list.map {
                        it.toCard()
                    }
                }
                data.collect {
                    emit(Resource.Success(it))
                }
            }catch (
                e: Exception
            ){
                emit(Resource.Error(e.message ?: "got empty message", e))
            }
        }
    }

    private suspend fun loadBookWithCards() {
        try {
        }
        catch (e: IOException){
            when(e){
                is SocketTimeoutException ->{
                    Log.d("BooksRepositoryImpl", e.message ?: "empty ioexception message")
                }
                is ConnectException -> {
                    Log.d("BooksRepositoryImpl", "unable to establish connection: ${e.message}")
                }
                is UnknownHostException -> {
                    Log.d("BooksRepositoryImpl", "unknown host: ${e.message}")
                }
                is SSLHandshakeException -> {
                    Log.d("BooksRepositoryImpl", "unable to handshake: ${e.message}")
                }
                else -> {
                    Log.d("BooksRepositoryImpl", "other exception: ${e.message}")
                }
            }
        }
        catch (e: HttpException){
            when(e.code()){
                400 -> {
                    Log.d("BooksRepositoryImpl", "bad request: ${e.message()}" )
                }
                401 -> {
                    Log.d("BooksRepositoryImpl", "unauthorized: ${e.message()}")
                }
                403 -> {
                    Log.d("BooksRepositoryImpl", "forbidden: ${e.message()} ")
                }
                404 -> {
                    Log.d("BooksRepositoryImpl", "not found: ${e.message()}")
                }
                500 -> {
                    Log.d("BooksRepositoryImpl", "server error: ${e.message()}")
                }
                503 -> {
                    Log.d("BooksRepositoryImpl", "server unavailable: ${e.message()}")
                }
                else ->{
                    Log.d("BooksRepositoryImpl", "other: ${e.message()}")
                }
            }
        }
    }

    override suspend fun getBookById(bookId: String): Book {
        return dao.getBookById(bookId).toBook()
    }

    private fun getMappedCards(response: BookInfoDto): List<CardEntity> {
        val bookId = response.id
        return response.cards.map {
            it.toEntity(bookId)
        }
    }

    private fun getMappedBooks(): List<BookEntity> {
        return emptyList()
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
        return dao.getFavouriteCardsByQueryAndTopics(query).map {list ->
            list.map {
                it.toCard()
            }
        }
    }

    override suspend fun uploadPdfFile(uri: String) {
        Log.d("Books", uri)
        val request = OneTimeWorkRequestBuilder<UploadFileWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setInputData(
                workDataOf(
                    PDF_URI_KEY to uri
                )
            )
            .build()
        Log.d("Books af", workManager.toString())
        workManager.enqueueUniqueWork(
            uniqueWorkName = "Upload file",
            existingWorkPolicy = ExistingWorkPolicy.REPLACE,
            request = request
        )
        Log.d("uploadPdfFile", "enqueued")
    }

    override fun searchCompilations(query: String): Flow<List<Compilation>> {
        return dao.searchCompilation(query).map { list->
            list.map {
                it.toCompilation()
            }
        }
    }

    override suspend fun updateBooksAndCards() {
        loadBookWithCards()
    }

    override fun getCardsOfCompilation(compilationId: Int): Flow<List<Card>> {
        return dao.getCompilationWithAllCards(compilationId).map { cards  ->
            Log.d("MainRepo", cards.joinToString(", "))
            cards.map {
                it.toCard()
            }
        }
    }

    override suspend fun getCompilationById(compilationId: Int): Compilation {
        return dao.getCompilationById(compilationId).toCompilation()
    }

    override suspend fun insertCardToCompilation(cardId: String, compilationId: Int) {
        dao.insertCardToCompilation(
            CardCompilationCrossRef(cardId, compilationId)
        )
    }

    override fun searchCompilationsWithCards(
        query: String,
        compilationId: Int
    ): Flow<List<Card>> {
        return dao.searchCompilationWithCards(query, compilationId).map {
            it.map { it.toCard() }
        }
    }

    override fun searchCompilationWithCardsByTopics(
        query: String,
        topics: List<String>,
        compilationId: Int
    ) : Flow<List<Card>>{
        return dao.searchCompilationWithCardsByTopics(query, compilationId).map {
            it.map {
                it.toCard()
            }
        }
    }

    companion object{
        const val PDF_URI_KEY = "pdf_uri"
    }
}