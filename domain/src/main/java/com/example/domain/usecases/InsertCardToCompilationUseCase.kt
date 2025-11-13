package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class InsertCardToCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
){
    suspend operator fun invoke(cardId: String, compilationId: Int) = repository.insertCardToCompilation(
        cardId,
        compilationId
    )
}