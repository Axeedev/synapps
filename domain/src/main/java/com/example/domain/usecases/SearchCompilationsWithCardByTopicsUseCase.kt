package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class SearchCompilationsWithCardByTopicsUseCase @Inject constructor(
    private val repository: BooksRepository
){
    operator fun invoke(
        query: String,
        compilationId: Int,
        topics: List<String>
    ) = repository.searchCompilationWithCardsByTopics(
        query,
        topics,
        compilationId
    )
}