package com.example.synapps.data.repository

import android.net.Uri
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Compilation
import com.example.synapps.domain.entities.Reference
import com.example.synapps.domain.entities.Type
import com.example.synapps.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow

class TestRepositoryImpl : BooksRepository {


    private val books = mutableListOf<Book>()
    private val cards = mutableListOf<Card>()
    private val compilations = mutableListOf<Compilation>()

    override fun getCardsOfBook(bookId: String): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override suspend fun getBookById(bookId: String): Book {
        TODO("Not yet implemented")
    }

    override fun getBooks(): Flow<List<Book>> {
        return flow {  emit(books) }
    }

    override fun getFavouriteCards(): Flow<List<Card>> {
        return flow { emit(cards) }
    }

    override fun getCardsByTopics(topics: List<String>): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override fun searchCardsByQuery(query: String): Flow<List<Card>> {
        return flow {
            emit(cards.filter { it.context.contains(query) })
        }
    }

    override fun getCardsByQueryAndTopics(
        query: String,
        topics: List<String>
    ): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override suspend fun getAllCompilations(): Flow<List<Compilation>> {
        return flow { emit(compilations) }
    }

    override fun searchCompilations(query: String): Flow<List<Compilation>> {
        return flow {
            emit(compilations.filter { it.name.contains(query) })
        }
    }

    override fun getCardsOfCompilation(compilationId: Int): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override fun searchCompilationsWithCards(
        query: String,
        compilationId: Int
    ): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override fun searchCompilationWithCardsByTopics(
        query: String,
        topics: List<String>,
        compilationId: Int
    ): Flow<List<Card>> {
        TODO("Not yet implemented")
    }

    override suspend fun getListOfCompilations(): List<Compilation> {
        return compilations
    }

    override suspend fun isCardExistsInCompilation(
        cardId: String,
        compilationId: Int
    ): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun getCompilationById(compilationId: Int): Compilation {
        return compilations.find { it.id == compilationId } ?: throw Exception()
    }

    override suspend fun addCardToFavourites(cardId: String) {
        cards.add(Card(
            cardId, Type.CONCEPT,
            context = "",
            bookTitle = "",
            author = "",
            references = Reference(listOf(), listOf()),
            isFavourite = true,
        ))
    }

    override suspend fun deleteCardFromFavourites(cardId: String) {
        cards.removeIf { it.id == cardId }
    }

    override suspend fun updateBooksAndCards() {
        TODO("Not yet implemented")
    }

    override suspend fun uploadPdfFile(uri: Uri) {
        TODO("Not yet implemented")
    }

    override suspend fun insertCompilation(compilation: Compilation) {
        compilations.add(compilation)
    }

    override suspend fun insertCardToCompilation(cardId: String, compilationId: Int) {
        TODO("Not yet implemented")
    }
}