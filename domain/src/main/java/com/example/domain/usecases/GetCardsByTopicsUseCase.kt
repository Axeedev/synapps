package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetCardsByTopicsUseCase @Inject constructor(
    private val repository: BooksRepository
){
    operator fun invoke(topics: List<String>) = repository.getCardsByTopics(topics)
}