package com.example.synapps.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BooksDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Query("SELECT * FROM cards WHERE bookId = :bookId")
    fun getCardsOfBook(bookId: String) : Flow<List<CardEntity>>

    @Query("SELECT * FROM books")
    fun getAllBooks() : Flow<List<BookEntity>>

    @Query("UPDATE cards SET isFavourite = :isFavourite WHERE id = :cardId")
    suspend fun changeFavouriteState(cardId: String, isFavourite: Boolean)

    @Query("SELECT * FROM cards WHERE isFavourite = 1")
    fun getFavouriteCards() : Flow<List<CardEntity>>


}