package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class LoadBooksUseCase @Inject constructor(
    private val booksRepository: BooksRepository
) {

    operator fun invoke() = booksRepository.getBooks()

}