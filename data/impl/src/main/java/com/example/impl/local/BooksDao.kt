package com.example.impl.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.IGNORE
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import com.example.impl.local.dbmodels.BookEntity
import com.example.impl.local.dbmodels.BookWithFavCount
import com.example.impl.local.dbmodels.CardCompilationCrossRef
import com.example.impl.local.dbmodels.CardEntity
import com.example.impl.local.dbmodels.CardWithBookEntity
import com.example.impl.local.dbmodels.CompilationEntity
import com.example.impl.local.dbmodels.CompilationWithSize
import com.example.impl.mappers.toCompilationWithSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


@Dao
interface BooksDao {

    @Insert(onConflict = IGNORE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Query(
        """
            SELECT cards.*, books.title, books.authors 
            FROM cards
            INNER JOIN books on cards.bookId == books.bookId
            WHERE cards.bookId == :bookId
        """)
    fun getCardsOfBook(bookId: String) : Flow<List<CardWithBookEntity>>

    @Insert(onConflict = IGNORE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Insert(onConflict = REPLACE)
    suspend fun insertBook(bookEntity: BookEntity)

    @Query("SELECT * FROM books")
    fun getAllBooks() : Flow<List<BookEntity>>

    @Query("UPDATE cards SET isFavourite = 1 WHERE id = :cardId")
    suspend fun addToFavourites(cardId: String)

    @Query("UPDATE cards SET isFavourite = 0 WHERE id = :cardId")
    suspend fun deleteFromFavourites(cardId: String)

    @Query("""
        SELECT cards.*, books.title, books.authors 
        FROM cards 
        INNER JOIN books on cards.bookId == books.bookId
        WHERE cards.isFavourite = 1
    """)
    fun getFavouriteCards() : Flow<List<CardWithBookEntity>>


    @Query("""
        SELECT cards.*, books.title, books.authors 
        FROM cards 
        INNER JOIN books on cards.bookId == books.bookId
        AND cards.isFavourite = 1
        """)
    fun getFavouriteCardsByTopics(): Flow<List<CardWithBookEntity>>

    @Query("""
        SELECT cards.*, books.title, books.authors
        FROM cards 
        INNER JOIN books on cards.bookId == books.bookId
        WHERE isFavourite = 1 
        AND content LIKE '%'|| :query || '%' 
        OR authors LIKE '%' || :query || '%'
        OR title LIKE '%' || :query || '%'
    """)
    fun searchFavouriteCards(query: String) : Flow<List<CardWithBookEntity>>

    @Query("""
        SELECT 
            b.bookId,
            b.title,
            b.editionNumber,
            b.year,
            b.publisher,
            b.authors,
            b.genres,
            b.coverUrl,
            COUNT(c.id) AS favouriteCount
        FROM books b
        LEFT JOIN cards c 
            ON b.bookId = c.bookId 
            AND c.isFavourite = 1
        GROUP BY b.bookId
    """)
    fun getBooksWithFavouriteCount(): Flow<List<BookWithFavCount>>

    @Query("""
        SELECT cards.*, books.title, books.authors
        FROM cards JOIN books on cards.bookId == books.bookId
        WHERE isFavourite = 1 AND (content LIKE '%'|| :query || '%' OR authors LIKE '%' || :query || '%'
        OR title LIKE '%' || :query || '%')
    """)
    fun getFavouriteCardsByQueryAndTopics(query: String): Flow<List<CardWithBookEntity>>

    @Query("SELECT * FROM compilations")
    fun getAllCompilations() : Flow<List<CompilationEntity>>

    @Insert
    suspend fun insertCompilation(compilationEntity: CompilationEntity)

    @Insert(onConflict = IGNORE)
    suspend fun insertCardToCompilation(cardCompilationCrossRef: CardCompilationCrossRef)

    @Query("""
        SELECT DISTINCT cards.*, books.title, books.authors
        FROM cards
        INNER JOIN card_collection_cross_ref on cards.id = card_collection_cross_ref.cardId
        INNER JOIN books on cards.bookId = books.bookId
        WHERE card_collection_cross_ref.compilationId = :compilationId
    """)
    fun getCompilationWithAllCards(compilationId: Int) : Flow<List<CardWithBookEntity>>

    @Query(
        """
            SELECT DISTINCT cards.*, books.title, books.authors
            FROM cards
            INNER JOIN card_collection_cross_ref 
            ON cards.id = card_collection_cross_ref.cardId
            INNER JOIN books 
            ON cards.bookId = books.bookId
            WHERE card_collection_cross_ref.compilationId = :compilationId
            AND cards.content LIKE '%' || :query || '%'
            OR authors LIKE '%'||:query||'%'
            OR title LIKE '%'||:query||'%'
        """
    )
    fun searchCompilationWithCards(query: String, compilationId: Int) : Flow<List<CardWithBookEntity>>
    @Query(
        """
            SELECT DISTINCT cards.*, books.title, books.authors
            FROM cards 
            INNER JOIN card_collection_cross_ref
            on cards.id = card_collection_cross_ref.cardId 
            INNER JOIN books on cards.bookId = books.bookId
            WHERE card_collection_cross_ref.compilationId = :compilationId
            AND content LIKE '%' ||:query||'%' 
            OR authors LIKE '%'||:query||'%'
            OR title LIKE '%'||:query||'%'
        """
    )
    fun searchCompilationWithCardsByTopics(query: String, compilationId: Int) : Flow<List<CardWithBookEntity>>


    @Query("SELECT * FROM compilations WHERE id = :id LIMIT 1")
    suspend fun getCompilationById(id: Int) : CompilationEntity

    @Query("SELECT * FROM compilations WHERE name LIKE '%'||:query||'%'")
    fun searchCompilation(query: String): Flow<List<CompilationEntity>>

    @Query("SELECT COUNT(cardId) FROM card_collection_cross_ref where compilationId = :id")
    suspend fun getCompilationSize(id: Int) : Int

    @Query("SELECT * FROM compilations")
    suspend fun getListOfCompilations() : List<CompilationEntity>

    @Query("""
        SELECT EXISTS (
        SELECT 1 FROM card_collection_cross_ref 
        WHERE card_collection_cross_ref.compilationId = :compilationId
        AND card_collection_cross_ref.cardId = :cardId
        )
    """)
    suspend fun isCardExistsInCompilation(cardId: String, compilationId: Int) : Boolean

    @Query("SELECT * FROM books WHERE bookId == :bookId LIMIT 1")
    suspend fun getBookById(bookId: String): BookEntity


    suspend fun getCompilationsWithSize() : Flow<List<CompilationWithSize>>{
        return getAllCompilations().map {list ->
            list.map{
                val size = getCompilationSize(it.id)
                it.toCompilationWithSize(size)
            }
        }
    }
}
