package com.example.impl.background

import android.content.Context
import android.net.Uri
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
import com.example.impl.auth.AuthRepository
import com.example.impl.remote.ApiService
import com.example.impl.repository.BooksRepositoryImpl.Companion.PDF_URI_KEY
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@HiltWorker
class UploadFileWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParameters: WorkerParameters,
    private val apiService: ApiService,
    private val workManager: WorkManager,
    private val authRepository: AuthRepository
) : CoroutineWorker(appContext, workerParameters) {

    override suspend fun doWork(): Result {
        return try {

            val uriString = inputData.getString(PDF_URI_KEY)
                ?: return Result.failure()

            val uri = uriString.toUri()

            Log.d("UploadWorker", "URI: $uriString")

            // 1. авторизация
            authRepository.ensureAuth()

            // 2. читаем файл безопасно
            val (fileName, fileBytes) = readFile(uri)
                ?: return Result.failure()

            // 3. multipart
            val requestBody = fileBytes.toRequestBody("application/pdf".toMediaType())

            val filePart = MultipartBody.Part.createFormData(
                name = "files",
                filename = fileName,
                body = requestBody
            )

            val response = apiService.uploadFile(listOf(filePart))

            // 4. обработка ответа
            if (!response.isSuccessful) {
                Log.e(
                    "UploadWorker",
                    "HTTP ${response.code()} ${response.errorBody()?.string()}"
                )
                return Result.failure()
            }

            val body = response.body()
                ?: return Result.failure()

            val bookId = body.files.firstOrNull()?.id
                ?: return Result.failure()

            enqueueExtractCards(bookId)

            Result.success()

        } catch (e: Exception) {
            Log.e("UploadWorker", "Upload failed", e)
            Result.failure()
        }
    }

    /**
     * Безопасное чтение файла (без OOM)
     */
    private fun readFile(uri: Uri): Pair<String, ByteArray>? {
        return try {
            val fileName = uri.lastPathSegment ?: "document.pdf"

            val bytes = appContext.contentResolver
                .openInputStream(uri)
                ?.use { it.readBytes() }
                ?: return null

            fileName to bytes

        } catch (e: Exception) {
            Log.e("UploadWorker", "File read error", e)
            null
        }
    }

    /**
     * запуск следующего воркера
     */
    private fun enqueueExtractCards(bookId: String) {
        val workData = workDataOf(
            ExtractCardFromBookWorker.BOOK_ID to bookId
        )

        val request = OneTimeWorkRequestBuilder<ExtractCardFromBookWorker>()
            .setInputData(workData)
            .addTag(WorkerTags.TAG)
            .build()

        workManager.enqueueUniqueWork(
            "extract cards",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}