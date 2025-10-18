package com.example.synapps.domain.usecases

import android.net.Uri
import com.example.synapps.domain.repository.BooksRepository
import javax.inject.Inject

class UploadPdfFileUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(uri: Uri){
        repository.uploadPdfFile(uri)
    }
}