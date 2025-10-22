package com.example.synapps.presentation.screens.cards

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Compilation
import com.example.synapps.domain.usecases.AddToFavouritesUseCase
import com.example.synapps.domain.usecases.DeleteFromFavouritesUseCase
import com.example.synapps.domain.usecases.GetAllCompilationsUseCase
import com.example.synapps.domain.usecases.GetCardsOfBookUseCase
import com.example.synapps.domain.usecases.InsertCardToCompilationUseCase
import com.example.synapps.domain.usecases.InsertCompilationUseCase
import com.spartapps.swipeablecards.ui.SwipeableCardDirection
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@HiltViewModel(
    assistedFactory = CardsViewModel.Factory::class
)
class CardsViewModel @AssistedInject constructor(
    private val getCardsOfBookUseCase: GetCardsOfBookUseCase,
    private val addToFavouritesUseCase: AddToFavouritesUseCase,
    private val getAllCompilationsUseCase: GetAllCompilationsUseCase,
    private val insertCompilationUseCase: InsertCompilationUseCase,
    private val deleteFromFavouritesUseCase: DeleteFromFavouritesUseCase,
    private val insertCardToCompilationUseCase: InsertCardToCompilationUseCase,
    @Assisted("bookId") private val bookId: String
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Loading)

    val state
        get() = _state.asStateFlow()

    init {
        getCardsOfBookUseCase(bookId)
            .onEach { list ->
                Log.d("CardsViewModel", list.joinToString(", "))
                _state.update { previous ->
                    if (previous is ScreenState.Loaded) {
                        previous.copy(cards = list)
                    } else ScreenState.Loaded(cards = list, mapOf(), 1)

                }
            }.launchIn(viewModelScope)

        viewModelScope.launch {
            getAllCompilationsUseCase()
                .onEach { list ->
                    _state.update { previous ->
                        if (previous is ScreenState.Loaded) {
                            val map = list.associateWith {
                                previous.compilations[it] ?: false
                            }
                            previous.copy(compilations = map)
                        } else {
                            val map = list.associateWith { false }
                            ScreenState.Loaded(listOf(), map, 1)
                        }
                    }
                }.collect()
        }

    }

    fun processCommand(
        cardsScreenCommand: CardsScreenCommand
    ) {
        when (cardsScreenCommand) {
            is CardsScreenCommand.SwipeCardRight -> {
                _state.update { prev ->
                    if (prev is ScreenState.Loaded) {
                        if (prev.currentCardIndex == prev.cards.size){
                            prev.copy()
                        }
                        else{
                            prev.copy(currentCardIndex = cardsScreenCommand.index + 1)
                        }
                    } else {
                        prev
                    }
                }
                viewModelScope.launch {
                    _state.update { prev ->
                        if (prev is ScreenState.Loaded) {
                            prev.copy(currentCardIndex = cardsScreenCommand.index + 1)
                        } else {
                            prev
                        }
                    }

                    addToFavouritesUseCase(
                        cardId = cardsScreenCommand.card.id,
                    )
                }

            }

            CardsScreenCommand.SwipeCardLeft -> {
                _state.update {state ->
                    if (state is ScreenState.Loaded){
                        if (state.currentCardIndex == state.cards.size){
                            state.copy()
                        }
                        else state.copy(currentCardIndex = state.currentCardIndex + 1)
                    } else state
                }
            }

            is CardsScreenCommand.CreateCompilation -> {
                viewModelScope.launch {
                    insertCompilationUseCase(
                        Compilation(
                            -1,
                            name = cardsScreenCommand.compilationName,
                            0
                        )
                    )
                }
            }

            is CardsScreenCommand.ToggleCompilation -> {
                _state.update { previousState ->
                    if (previousState is ScreenState.Loaded) {
                        val oldMap = previousState.compilations.toMutableMap()
                        val oldValue = oldMap[cardsScreenCommand.compilation] ?: false
                        oldMap[cardsScreenCommand.compilation] = !oldValue
                        previousState.copy(compilations = oldMap)
                    } else previousState

                }
            }

            is CardsScreenCommand.ClickSaveButton -> {
                val currentState = _state.value
                viewModelScope.launch {
                    if (currentState is ScreenState.Loaded) {
                        currentState.selectedCompilations.forEach {
                            launch {
                                insertCardToCompilationUseCase(
                                    cardId = cardsScreenCommand.cardId,
                                    compilationId = it.id
                                )
                            }
                        }
                    }
                }

            }

        }
    }

    sealed interface CardsScreenCommand {


        data class SwipeCardRight(
            val card: Card,
            val index: Int
        ) : CardsScreenCommand

        data object SwipeCardLeft : CardsScreenCommand

        data class CreateCompilation(
            val compilationName: String
        ) : CardsScreenCommand


        data class ToggleCompilation(val compilation: Compilation) : CardsScreenCommand

        data class ClickSaveButton(val cardId: String) : CardsScreenCommand

    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data object Loading : ScreenState

        data class Loaded(
            val cards: List<Card>,
            val compilations: Map<Compilation, Boolean>,
            val currentCardIndex: Int,
        ) : ScreenState {
            val size = cards.size
            val selectedCompilations
                get() = compilations.filter {
                    it.value
                }.map {
                    it.key
                }

            val isButtonEnabled: Boolean
                get() = compilations.values.any {
                    it
                }
        }

    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("bookId") bookId: String
        ): CardsViewModel
    }


}