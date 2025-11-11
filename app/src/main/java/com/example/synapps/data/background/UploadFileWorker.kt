package com.example.synapps.data.background

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.synapps.data.remote.ApiService
import com.example.synapps.data.repository.BooksRepositoryImpl.Companion.PDF_URI_KEY
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@HiltWorker
class UploadFileWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,
    private val notificationsHelper: NotificationsHelper

) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        val uri = inputData.getString(PDF_URI_KEY) ?: return Result.failure()
        context.contentResolver.openInputStream(uri.toUri()).use { inputStream ->
            val bytes = inputStream?.readBytes()
            val requestBody = bytes?.toRequestBody("application/pdf".toMediaType()) ?: return Result.failure()
            val filePart = MultipartBody.Part.createFormData(
                "file", "document.pdf", requestBody
            )
            Log.d("UploadFileWorker", filePart.body.toString() )
            val response = apiService.uploadFile(
                file = listOf(filePart)
            )
            Log.d("UploadFileWorker", response.toString())
            notificationsHelper.showNewCardsNotification(listOf())
        }

        return Result.success()
    }

}