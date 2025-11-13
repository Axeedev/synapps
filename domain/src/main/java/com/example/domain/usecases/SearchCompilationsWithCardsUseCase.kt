package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class SearchCompilationsWithCardsUseCase @Inject constructor(
    private val repository: BooksRepository
){
    operator fun invoke(query: String, compilationId: Int) = repository.searchCompilationsWithCards(
        query,
        compilationId
    )
}