package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class SearchCardsByQueryUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    operator fun invoke(query: String) = repository.searchCardsByQuery(query)
}