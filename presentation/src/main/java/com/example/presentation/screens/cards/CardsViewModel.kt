package com.example.presentation.screens.cards

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entities.Book
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.usecases.AddToFavouritesUseCase
import com.example.domain.usecases.GetAllCompilationsUseCase
import com.example.domain.usecases.GetBookByIdUseCase
import com.example.domain.usecases.GetCardsOfBookUseCase
import com.example.domain.usecases.InsertCardToCompilationUseCase
import com.example.domain.usecases.InsertCompilationUseCase
import com.example.domain.usecases.IsCardExistsInCompilationUseCase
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
import kotlin.collections.associateWith
import kotlin.collections.filter


@HiltViewModel(
    assistedFactory = CardsViewModel.Factory::class
)
class CardsViewModel @AssistedInject constructor(
    private val getCardsOfBookUseCase: GetCardsOfBookUseCase,
    private val addToFavouritesUseCase: AddToFavouritesUseCase,
    private val getAllCompilationsUseCase: GetAllCompilationsUseCase,
    private val insertCompilationUseCase: InsertCompilationUseCase,
    private val insertCardToCompilationUseCase: InsertCardToCompilationUseCase,
    private val isCardExistsInCompilationUseCase: IsCardExistsInCompilationUseCase,
    private val getBookByIdUseCase: GetBookByIdUseCase,
    @Assisted("bookId") private val bookId: String
) : ViewModel() {

    private val _state: MutableStateFlow<ScreenState> = MutableStateFlow(ScreenState.Loading)

    val state
        get() = _state.asStateFlow()

    init {
//        viewModelScope.launch {
//            val book = getBookByIdUseCase(bookId)
//            _state.update {prev ->
//                if (prev is ScreenState.Loaded){
//                    prev.copy(book = book)
//                }
//                else {
//                    ScreenState.Loaded(
//                        cards = listOf(),
//                        mapOf(),
//                        1,
//                        book = book)
//                }
//            }
//        }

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
//                            val currentCardId = previous.cards[previous.currentCardIndex-1].id
                            val map = list.associateWith {
//                                isCardExistsInCompilationUseCase(
//                                    currentCardId,
//                                    it.id
//                                )
                                false
                            }
                            previous.copy(compilations = map, listCompilations = list)
                        } else {
                            ScreenState.Loaded(listOf(), mapOf(), 1, list)
                        }
                    }
                }.collect()
        }

    }

    fun processCommand(
        cardsScreenCommand: CardsScreenCommand
    ) {
        when (cardsScreenCommand) {
            is CardsScreenCommand.SwipeCard -> {
                viewModelScope.launch {
                    _state.update { prev ->
                        if (prev is ScreenState.Loaded) {
                            if (prev.currentCardIndex == prev.cards.size) {
                                prev
                            } else {
                                val map = prev.listCompilations.associateWith {
                                    isCardExistsInCompilationUseCase(
                                        cardId = prev.cards[prev.currentCardIndex].id,
                                        compilationId = it.id
                                    )
                                }
                                prev.copy(currentCardIndex = cardsScreenCommand.swipeDirection.index + 1, compilations = map)
                            }
                        } else {
                            prev
                        }
                    }
                    when(val direction = cardsScreenCommand.swipeDirection){
                        is SwipeDirection.SwipeLeft -> {
                        }
                        is SwipeDirection.SwipeRight -> {
                            addToFavouritesUseCase(cardId = direction.card.id)
                        }
                    }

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

            is CardsScreenCommand.InputCompilationName -> {
                _state.update {prev ->
                    if (prev is ScreenState.Loaded){
                        prev.copy(createCompilationQuery = cardsScreenCommand.name)
                    }
                    else prev
                }
            }
        }
    }

    sealed interface CardsScreenCommand {


        data class SwipeCard(
            val swipeDirection: SwipeDirection
        ) : CardsScreenCommand

        data class CreateCompilation(
            val compilationName: String
        ) : CardsScreenCommand


        data class ToggleCompilation(val compilation: Compilation) : CardsScreenCommand

        data class ClickSaveButton(val cardId: String) : CardsScreenCommand

        data class InputCompilationName(val name: String) : CardsScreenCommand

    }


    sealed interface ScreenState {
        data object Initial : ScreenState

        data object Loading : ScreenState

        data class Loaded(
            val cards: List<Card>,
            val compilations: Map<Compilation, Boolean>,
            val currentCardIndex: Int,
            val listCompilations: List<Compilation> = listOf(),
            val createCompilationQuery: String = "",
            val book: Book = Book(
                id = "",
                title = "Book title",
                editionNumber = 0,
                year = 0,
                publisher = "",
                authors = "",
                genres = ""
            ),
        ) : ScreenState {
            val size = cards.size
            val selectedCompilations
                get() = compilations.filter {
                    it.value
                }.map {
                    it.key
                }

            val isSaveCardButtonEnabled: Boolean
                get() = compilations.values.any {
                    it
                }
            val isCreateCompilationButtonEnabled
                get() = createCompilationQuery.isNotEmpty()
        }

    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("bookId") bookId: String
        ): CardsViewModel
    }

     sealed class SwipeDirection(open val index: Int){

        data class SwipeRight(
            val card: Card,
            override val index: Int
        ) : SwipeDirection(index)

        data class SwipeLeft(
            override val index: Int
        ) : SwipeDirection(index)

    }


}