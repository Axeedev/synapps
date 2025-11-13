package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class AddToFavouritesUseCase@Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(cardId: String){
        repository.addCardToFavourites(cardId)
    }
}