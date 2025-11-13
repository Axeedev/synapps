package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetBookByIdUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(bookId: String) = repository.getBookById(bookId)
}