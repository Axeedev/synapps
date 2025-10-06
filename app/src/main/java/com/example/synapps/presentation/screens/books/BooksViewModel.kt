package com.example.synapps.presentation.screens.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.BookWithCards
import com.example.synapps.domain.usecases.LoadBooksUseCase
import com.example.synapps.domain.usecases.UpdateBooksAndCardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val loadBooksUseCase: LoadBooksUseCase,
    private val updateBooksAndCardsUseCase: UpdateBooksAndCardsUseCase
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Initial)

    val state
        get() = _state.asStateFlow()


    init {
        viewModelScope.launch {
            updateBooksAndCardsUseCase()
            loadBooksUseCase()
                .collect {list ->
                    _state.value = ScreenState.Loaded(list)
                }
        }
    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data class Loaded(val books: List<Book>) : ScreenState
    }
}