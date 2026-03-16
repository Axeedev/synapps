package com.example.impl.background

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.api.WorkerTags
import com.example.impl.remote.ApiService
import com.example.impl.repository.BooksRepositoryImpl.Companion.PDF_URI_KEY
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@HiltWorker
class UploadFileWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,
    private val workManager: WorkManager

) : CoroutineWorker(appContext, workerParameters) {

    override suspend fun doWork(): Result {
        val uriString = inputData.getString(PDF_URI_KEY) ?: return Result.failure()
        val uri = uriString.toUri()

        Log.d("worker: uri:", uriString)

        return try {
            val parts = mutableListOf<MultipartBody.Part>()

            appContext.contentResolver.openInputStream(uri).use { inputStream ->
                val bytes = inputStream?.readBytes() ?: return Result.failure()

                val requestBody = bytes.toRequestBody("application/pdf".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    name = "files",
                    filename = "document.pdf",
                    body = requestBody
                )

                parts.add(filePart)
            }

            try {
                val response = apiService.uploadFile(parts)
                if (response.isSuccessful) {
                    Log.d("UploadFileWorker", "Response: $response")
                    val responseBody = response.body() ?: return Result.failure()

                    responseBody.let { response ->
                        val bookId = response.files.first().id

                        val workData = workDataOf(ExtractCardFromBookWorker.BOOK_ID to bookId)

                        val workRequest = OneTimeWorkRequestBuilder<ExtractCardFromBookWorker>()
                            .setInputData(workData)
                            .addTag(WorkerTags.TAG)
                            .build()

                        workManager.enqueueUniqueWork(
                            uniqueWorkName = "extract cards",
                            existingWorkPolicy = ExistingWorkPolicy.REPLACE,
                            workRequest
                        )

                        Result.success()
                    }

                    Result.failure()


                } else Result.failure()

            } catch (e: Exception) {
                Log.d("UploadFileWorker", "Response: $e")

                Result.failure()
            }

        } catch (e: Exception) {
            Log.e("UploadFileWorker", "Upload failed", e)
            Result.failure()
        }
    }

}