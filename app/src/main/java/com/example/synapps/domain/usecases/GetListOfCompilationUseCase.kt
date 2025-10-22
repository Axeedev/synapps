package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class GetListOfCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke() = repository.getListOfCompilations()
}