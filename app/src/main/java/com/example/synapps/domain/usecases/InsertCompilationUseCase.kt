package com.example.synapps.domain.usecases

import com.example.synapps.domain.entities.Compilation
import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class InsertCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(compilation: Compilation) = repository.insertCompilation(compilation)
}