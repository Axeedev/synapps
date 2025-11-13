package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetListOfCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke() = repository.getListOfCompilations()
}