package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class GetCompilationByIdUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(id: Int) = repository.getCompilationById(id)
}