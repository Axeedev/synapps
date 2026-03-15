package com.example.domain.repository

import com.example.domain.entities.Book
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import kotlinx.coroutines.flow.Flow

interface BooksRepository {

    fun getCardsOfBook(bookId: String) : Flow<Resource<List<Card>>>

    fun getBooks() : Flow<Resource<List<Book>>>

    fun getFavouriteCards() : Flow<Resource<List<Card>>>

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

    suspend fun uploadPdfFile(uri: String)

    suspend fun insertCompilation(compilation: Compilation)

    suspend fun insertCardToCompilation(cardId: String, compilationId: Int)

}