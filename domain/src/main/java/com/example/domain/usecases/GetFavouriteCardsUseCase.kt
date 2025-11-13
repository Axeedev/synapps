package com.example.domain.usecases

import com.example.domain.repository.BooksRepository
import javax.inject.Inject

class GetFavouriteCardsUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    operator fun invoke() = repository.getFavouriteCards()
}