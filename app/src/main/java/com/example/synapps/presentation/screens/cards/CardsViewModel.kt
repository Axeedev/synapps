package com.example.synapps.presentation.screens.cards

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.usecases.ChangeFavouriteStateUseCase
import com.example.synapps.domain.usecases.GetCardsOfBookUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@HiltViewModel(
    assistedFactory = CardsViewModel.Factory::class
)
class CardsViewModel @AssistedInject constructor(
    private val getCardsOfBookUseCase: GetCardsOfBookUseCase,
    private val changeFavouriteStateUseCase: ChangeFavouriteStateUseCase,
    @Assisted("bookId") private val bookId: String
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Loading)

    val state
        get() = _state.asStateFlow()

    init {
        getCardsOfBookUseCase(bookId)
            .onEach { list ->
                Log.d("CardsViewModel", list.joinToString(", "))
                _state.value = ScreenState.Loaded(list, 0)
            }.launchIn(viewModelScope)
    }

    fun processCommand(
        cardsScreenCommand: CardsScreenCommand
    ) {
        when (cardsScreenCommand) {
            is CardsScreenCommand.SwipeCard -> {
                _state.update { prev ->
                    if (prev is ScreenState.Loaded){
                        prev.copy(currentCardIndex = cardsScreenCommand.index + 1)
                    }else{
                        prev
                    }
                }
                viewModelScope.launch {
                    when (cardsScreenCommand.direction) {
                        Direction.LEFT -> {

                        }
                        Direction.RIGHT -> {
                            changeFavouriteStateUseCase(
                                cardId = cardsScreenCommand.card.id,
                                isFavourite = cardsScreenCommand.card.isFavourite
                            )
                        }
                    }
                }

            }
        }
    }

    sealed interface CardsScreenCommand {


        data class SwipeCard(
            val direction: Direction,
            val card: Card,
            val index: Int
        ) : CardsScreenCommand


    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data object Loading : ScreenState

        data class Loaded(
            val cards: List<Card>,
            val currentCardIndex: Int
        ) : ScreenState {
            val size = cards.size
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("bookId") bookId: String
        ): CardsViewModel
    }

    enum class Direction {
        LEFT, RIGHT
    }
}