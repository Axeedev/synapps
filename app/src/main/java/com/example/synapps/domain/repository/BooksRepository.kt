package com.example.synapps.domain.repository

import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.Card
import kotlinx.coroutines.flow.Flow

interface BooksRepository {

    fun getCardsOfBook(bookId: String) : Flow<List<Card>>
    fun getBooks() : Flow<List<Book>>
    fun getFavouriteCards() : Flow<List<Card>>


    suspend fun addToFavourites(cardId: String, isFavourite: Boolean)
    suspend fun updateBooksAndCards()


}