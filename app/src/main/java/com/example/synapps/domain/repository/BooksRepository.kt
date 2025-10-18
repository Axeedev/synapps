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
    fun getAllCompilations(): Flow<List<Compilation>>
    fun searchCompilations(query: String): Flow<List<Compilation>>


    suspend fun addToFavourites(cardId: String)
    suspend fun deleteFromFavourites(cardId: String)
    suspend fun updateBooksAndCards()
    suspend fun uploadPdfFile(uri: Uri)
    suspend fun insertCompilation(compilation: Compilation)

}