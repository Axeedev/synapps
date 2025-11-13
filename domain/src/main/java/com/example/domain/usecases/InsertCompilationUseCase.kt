package com.example.domain.usecases

import com.example.domain.entities.Compilation
import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class InsertCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(compilation: Compilation) = repository.insertCompilation(compilation)
}