package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class IsCardExistsInCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(cardId: String, compilationId: Int) = repository.isCardExistsInCompilation(
        cardId,
        compilationId
    )
}