package com.example.data.background

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.remote.ApiService
import com.example.data.repository.BooksRepositoryImpl.Companion.PDF_URI_KEY
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import okhttp3.RequestBody.Companion.toRequestBody

@HiltWorker
class UploadFileWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,

) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        val uriString = inputData.getString(PDF_URI_KEY) ?: return Result.failure()
        val uri = uriString.toUri()

        Log.d("worker: uri:", uriString)

        return try {
            val parts = mutableListOf<MultipartBody.Part>()

            context.contentResolver.openInputStream(uri).use { inputStream ->
                val bytes = inputStream?.readBytes() ?: return Result.failure()

                val requestBody = bytes.toRequestBody("application/pdf".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    name = "files",
                    filename = "document.pdf",
                    body = requestBody
                )

                parts.add(filePart)
            }

            val response = try {
                apiService.uploadFile(parts)
            } catch (e: Exception) {
                Log.d("UploadFileWorker", "Response: $e")
            }

            Log.d("UploadFileWorker", "Response: $response")
            Result.success()
        } catch (e: Exception) {
            Log.e("UploadFileWorker", "Upload failed", e)
            Result.failure()
        }
    }

}