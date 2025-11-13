package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetCardsByQueryAndTopicsUseCase @Inject constructor(
    private val repository: BooksRepository,
) {
    operator fun invoke(
        query: String, topics:List<String>
    ) = repository.getCardsByQueryAndTopics(
        query,
        topics
    )
}