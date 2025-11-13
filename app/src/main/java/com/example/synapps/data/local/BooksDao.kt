package com.example.synapps.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.IGNORE
import androidx.room.Query
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardCompilationCrossRef
import com.example.synapps.data.local.dbmodels.CardEntity
import com.example.synapps.data.local.dbmodels.CardWithBookEntity
import com.example.synapps.data.local.dbmodels.CompilationEntity
import com.example.synapps.data.local.dbmodels.CompilationWithSize
import com.example.synapps.data.mappers.toCompilationWithSize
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
        WHERE type in (:topics) 
        AND cards.isFavourite = 1
        """)
    fun getFavouriteCardsByTopics(topics: List<String>): Flow<List<CardWithBookEntity>>

    @Query("""
        SELECT cards.*, books.title, books.authors
        FROM cards 
        INNER JOIN books on cards.bookId == books.bookId
        WHERE isFavourite = 1 
        AND content LIKE '%'|| :query || '%' 
        OR authors LIKE '%' || :query || '%'
        OR type LIKE '%' || :query || '%' 
        OR title LIKE '%' || :query || '%'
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
            AND type in (:topics)
            AND content LIKE '%' ||:query||'%' 
            OR authors LIKE '%'||:query||'%'
            OR title LIKE '%'||:query||'%'
        """
    )
    fun searchCompilationWithCardsByTopics(query: String, compilationId: Int, topics: List<String>) : Flow<List<CardWithBookEntity>>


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
