package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class GetCardsOfBookUseCase @Inject constructor(
    private val repository: BooksRepository
){
    operator fun invoke(bookId: String) = repository.getCardsOfBook(bookId)

}