package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class ChangeFavouriteStateUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(cardId: String, isFavourite: Boolean){
        repository.changeFavouriteState(cardId, isFavourite)
    }
}