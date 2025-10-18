package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class LoadBooksUseCase @Inject constructor(
    private val booksRepository: BooksRepository
) {

    operator fun invoke() = booksRepository.getBooks()

}