package com.example.synapps.domain.usecases

import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class GetAllCompilationsUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    operator fun invoke() = repository.getAllCompilations()
}