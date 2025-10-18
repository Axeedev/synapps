package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class SearchCompilationUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    operator fun invoke(query: String) = repository.searchCompilations(query)
}