package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetCardsOfCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {

    operator fun invoke(compilationId: Int) = repository.getCardsOfCompilation(compilationId)
}