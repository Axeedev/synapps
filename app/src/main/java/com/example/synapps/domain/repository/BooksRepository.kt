package com.example.synapps.domain.repository

import android.net.Uri
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Compilation
import kotlinx.coroutines.flow.Flow

interface BooksRepository {

    fun getCardsOfBook(bookId: String) : Flow<List<Card>>
    fun getBooks() : Flow<List<Book>>
    fun getFavouriteCards() : Flow<List<Card>>
    fun getCardsByTopics(topics: List<String>) : Flow<List<Card>>
    fun searchCardsByQuery(query: String) : Flow<List<Card>>
    fun getCardsByQueryAndTopics(query: String, topics: List<String>): Flow<List<Card>>
    suspend fun getAllCompilations(): Flow<List<Compilation>>
    fun searchCompilations(query: String): Flow<List<Compilation>>
    fun getCardsOfCompilation(compilationId: Int): Flow<List<Card>>
    fun searchCompilationsWithCards(query: String, compilationId: Int) : Flow<List<Card>>
    fun searchCompilationWithCardsByTopics(
        query: String, topics: List<String>, compilationId: Int
    ) : Flow<List<Card>>


    suspend fun getBookById(bookId: String) : Book
    suspend fun getListOfCompilations() : List<Compilation>
    suspend fun isCardExistsInCompilation(cardId: String, compilationId: Int): Boolean
    suspend fun getCompilationById(compilationId: Int) : Compilation
    suspend fun addCardToFavourites(cardId: String)
    suspend fun deleteCardFromFavourites(cardId: String)
    suspend fun updateBooksAndCards()
    suspend fun uploadPdfFile(uri: Uri)
    suspend fun insertCompilation(compilation: Compilation)
    suspend fun insertCardToCompilation(cardId: String, compilationId: Int)

}