package com.example.presentation.screens.books

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.api.WorkerTags
import com.example.domain.entities.Book
import com.example.domain.repository.Resource
import com.example.domain.usecases.LoadBooksUseCase
import com.example.domain.usecases.UpdateBooksAndCardsUseCase
import com.example.domain.usecases.UploadPdfFileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val loadBooksUseCase: LoadBooksUseCase,
    private val uploadPdfFileUseCase: UploadPdfFileUseCase,
    private val updateBooksAndCardsUseCase: UpdateBooksAndCardsUseCase,
    private val workManager: WorkManager
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Initial)

    val state
        get() = _state.asStateFlow()


    init {
        viewModelScope.launch {
            updateBooksAndCardsUseCase()
            _state.value = ScreenState.Loading
            loadBooksUseCase()
                .collect { resource ->
                    when (resource) {
                        is Resource.Error -> {
                            _state.value = ScreenState.Error(resource.message)
                        }

                        Resource.Loading -> {
                            _state.value = ScreenState.Loading
                        }

                        is Resource.Success<List<Book>> -> {
                            _state.value = ScreenState.Loaded(resource.data)
                        }
                    }
                }
        }
    }
    init {
        viewModelScope.launch {
            subscribeWorkInfo()
        }
    }

    suspend fun subscribeWorkInfo() {
        workManager.getWorkInfosByTagFlow(
            WorkerTags.TAG
        ).collect { workInfos ->
            workInfos.forEach { workInfo ->
                when (workInfo.state) {
                    WorkInfo.State.ENQUEUED -> {
                        _state.update { previous ->
                            if (previous is ScreenState.Loaded) {
                                previous.copy(isBookProcessing = true)
                            } else previous
                        }
                    }

                    WorkInfo.State.RUNNING -> {
                        _state.update { previous ->
                            if (previous is ScreenState.Loaded) {
                                previous.copy(isBookProcessing = true)
                            } else previous
                        }
                    }

                    else -> {
                        _state.update { previous ->
                            if (previous is ScreenState.Loaded) {
                                previous.copy(isBookProcessing = false)
                            } else previous
                        }
                    }
                }
            }
        }
    }

    fun processCommand(command: BooksCommand) {
        when (command) {
            is BooksCommand.UploadPdfFile -> {
                viewModelScope.launch {
                    uploadPdfFileUseCase(command.uri.toString())
                }

            }
        }
    }


    sealed interface BooksCommand {
        data class UploadPdfFile(val uri: Uri) : BooksCommand
    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data object Loading : ScreenState

        data class Error(val message: String) : ScreenState

        data class Loaded(
            val books: List<Book>,
            val isBookProcessing: Boolean = false
        ) : ScreenState
    }
}