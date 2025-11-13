package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class DeleteFromFavouritesUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(cardId: String) = repository.deleteCardFromFavourites(cardId)
}