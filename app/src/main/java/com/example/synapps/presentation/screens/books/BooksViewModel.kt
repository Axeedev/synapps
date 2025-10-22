package com.example.synapps.presentation.screens.books

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.usecases.LoadBooksUseCase
import com.example.synapps.domain.usecases.UpdateBooksAndCardsUseCase
import com.example.synapps.domain.usecases.UploadPdfFileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val loadBooksUseCase: LoadBooksUseCase,
    private val uploadPdfFileUseCase: UploadPdfFileUseCase,
    private val updateBooksAndCardsUseCase: UpdateBooksAndCardsUseCase
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Initial)

    val state
        get() = _state.asStateFlow()


    init {
        viewModelScope.launch {
            updateBooksAndCardsUseCase()
            _state.value = ScreenState.Loading
            loadBooksUseCase()
                .collect { list ->
                    _state.value = ScreenState.Loaded(list)
                }
        }
    }

    fun processCommand(command: BooksCommand) {
        when (command) {
            is BooksCommand.UploadPdfFile -> {
                viewModelScope.launch {
                    uploadPdfFileUseCase(command.uri)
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

        data class Loaded(val books: List<Book>) : ScreenState
    }
}