package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class GetCardsByTopicsUseCase @Inject constructor(
    private val repository: BooksRepository
){
    suspend operator fun invoke(topics: List<String>) = repository.getCardsByTopics(topics)
}