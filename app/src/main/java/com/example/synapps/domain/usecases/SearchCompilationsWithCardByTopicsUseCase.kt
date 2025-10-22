package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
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