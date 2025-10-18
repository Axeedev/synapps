package com.example.synapps.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardEntity
import com.example.synapps.data.local.dbmodels.CardWithBookEntity
import com.example.synapps.data.local.dbmodels.CompilationEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BooksDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Query(
        """SELECT cards.*, books.title, books.authors 
        FROM cards INNER JOIN books on cards.bookId == books.bookId
        WHERE cards.bookId == :bookId
        """)
    fun getCardsOfBook(bookId: String) : Flow<List<CardWithBookEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Query("SELECT * FROM books")
    fun getAllBooks() : Flow<List<BookEntity>>

    @Query("UPDATE cards SET isFavourite = 1 WHERE id = :cardId")
    suspend fun addToFavourites(cardId: String)

    @Query("UPDATE cards SET isFavourite = 0 WHERE id = :cardId")
    suspend fun deleteFromFavourites(cardId: String)

    @Query("""
        SELECT cards.*, books.title, books.authors 
        FROM cards INNER JOIN books on cards.bookId == books.bookId
        WHERE cards.isFavourite = 1
    """)
    fun getFavouriteCards() : Flow<List<CardWithBookEntity>>


    @Query("""
        SELECT cards.*, books.title, books.authors 
        FROM cards INNER JOIN books on cards.bookId == books.bookId
        WHERE type in (:topics) AND cards.isFavourite = 1
        """)
    fun getFavouriteCardsByTopics(topics: List<String>): Flow<List<CardWithBookEntity>>

    @Query("""
        SELECT cards.*, books.title, books.authors
        FROM cards INNER JOIN books on cards.bookId == books.bookId
        WHERE isFavourite = 1 AND content LIKE '%'|| :query || '%' OR authors LIKE '%' || :query || '%'
        OR type LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%'
    """)
    fun searchFavouriteCards(query: String) : Flow<List<CardWithBookEntity>>

    @Query("""
        SELECT cards.*, books.title, books.authors
        FROM cards JOIN books on cards.bookId == books.bookId
        WHERE isFavourite = 1 AND type in (:topics) AND (content LIKE '%'|| :query || '%' OR authors LIKE '%' || :query || '%'
        OR type LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%')
    """)
    fun getFavouriteCardsByQueryAndTopics(query: String, topics: List<String>): Flow<List<CardWithBookEntity>>

    @Query("SELECT * FROM compilations")
    fun getAllCompilations() : Flow<List<CompilationEntity>>

    @Insert
    suspend fun insertCompilation(compilationEntity: CompilationEntity)

    @Query("SELECT * FROM compilations WHERE name LIKE '%'||:query||'%'")
    fun searchCompilation(query: String): Flow<List<CompilationEntity>>

}
