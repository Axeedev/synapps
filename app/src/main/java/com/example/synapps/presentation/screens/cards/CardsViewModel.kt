package com.example.synapps.presentation.screens.cards

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.usecases.GetCardsOfBookUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


@HiltViewModel(
    assistedFactory = CardsViewModel.Factory::class
)
class CardsViewModel @AssistedInject constructor(
    private val getCardsOfBookUseCase: GetCardsOfBookUseCase,
    @Assisted("bookId") private val bookId: String
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Initial)

    val state
        get() = _state.asStateFlow()

    init {
        getCardsOfBookUseCase(bookId)
            .onEach{ list ->
                Log.d("CardsViewModel", list.joinToString(", "))
                _state.value = ScreenState.Loaded(list)
            }.launchIn(viewModelScope)
    }

    fun processCommand(
        cardsScreenCommand: CardsScreenCommand
    ){
        when(cardsScreenCommand) {
            is CardsScreenCommand.AddToFavourites -> {

            }
        }
    }

    sealed interface CardsScreenCommand{

        data class AddToFavourites(val card: Card) : CardsScreenCommand

    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data class Loaded(
            val cards: List<Card>
        ) : ScreenState
    }

    @AssistedFactory
    interface Factory{
        fun create(
            @Assisted("bookId") bookId: String
        ) : CardsViewModel
    }
}