package com.example.presentation.screens.favourites

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.entities.Type
import com.example.domain.usecases.DeleteFromFavouritesUseCase
import com.example.domain.usecases.GetAllCompilationsUseCase
import com.example.domain.usecases.GetCardsByQueryAndTopicsUseCase
import com.example.domain.usecases.GetCardsByTopicsUseCase
import com.example.domain.usecases.GetCardsOfCompilationUseCase
import com.example.domain.usecases.GetCompilationByIdUseCase
import com.example.domain.usecases.GetFavouriteCardsUseCase
import com.example.domain.usecases.SearchCompilationUseCase
import com.example.domain.usecases.SearchCompilationsWithCardByTopicsUseCase
import com.example.domain.usecases.SearchCompilationsWithCardsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.toMutableMap


@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel(assistedFactory = FavouritesViewModel.CardsFactory::class)
class FavouritesViewModel @AssistedInject constructor(
    private val getFavouriteCardsUseCase: GetFavouriteCardsUseCase,
    private val deleteFromFavouritesUseCase: DeleteFromFavouritesUseCase,
    private val getCardsByTopicsUseCase: GetCardsByTopicsUseCase,
    private val getCardsByQueryAndTopicsUseCase: GetCardsByQueryAndTopicsUseCase,
    private val getAllCompilationsUseCase: GetAllCompilationsUseCase,
    private val searchCompilationUseCase: SearchCompilationUseCase,
    private val getCardsOfCompilationUseCase: GetCardsOfCompilationUseCase,
    private val searchCompilationsWithCardsUseCase: SearchCompilationsWithCardsUseCase,
    private val searchCompilationsWithCardByTopicsUseCase: SearchCompilationsWithCardByTopicsUseCase,
    private val getCompilationByIdUseCase: GetCompilationByIdUseCase,
    @Assisted("openReason") private val openReason: OpenReason
) : ViewModel() {

    private val _state: MutableStateFlow<FavouritesScreenState> = MutableStateFlow(
        FavouritesScreenState.Loaded()
    )
    val state
        get() = _state.asStateFlow()

    private val _queryCards = MutableStateFlow("")
    private val _queryCompilations = MutableStateFlow("")


    init {
        if (openReason is OpenReason.OpenCardsOfCompilation){
            viewModelScope.launch {
                val compilation = getCompilationByIdUseCase(openReason.id)
                _state.update {previous ->
                    if (previous is FavouritesScreenState.Loaded){
                        previous.copy(title=compilation.name)
                    }else FavouritesScreenState.Loaded(title = compilation.name)
                }
            }
        }
        subscribeQueryAndTypes()
        subscribeSelectedTypes()
        subscribeCompilations()
    }
    suspend fun subscribe(){


    }


    fun processCommand(command: FavouritesCommand) {
        when (command) {
            is FavouritesCommand.InputQuerySearchCards -> {
                _queryCards.value = command.query
            }

            is FavouritesCommand.RemoveFromFavourites -> {
                viewModelScope.launch {
                    deleteFromFavouritesUseCase(command.cardId)
                }
            }

            is FavouritesCommand.ToggleType -> {
                _state.update { previousState ->
                    if (previousState is FavouritesScreenState.Loaded) {
                        val previousMap = previousState.filterTypes.toMutableMap()
                        val previousValue = previousMap[command.type] ?: false
                        previousMap[command.type] = !previousValue
                        previousState.copy(filterTypes = previousMap)

                    } else previousState

                }
            }
            is FavouritesCommand.InputQuerySearchCompilations -> {
                _queryCompilations.value = command.query
            }
        }
    }

    private fun subscribeSelectedTypes() {
        _state.filterIsInstance<FavouritesScreenState.Loaded>().map {
            it.selectedTypes
        }.distinctUntilChanged().map { list ->
            list.map {
                it.type
            }
        }.flatMapLatest {
            when (openReason) {
                is OpenReason.OpenCardsOfCompilation -> {
                    Log.d("MainView", "${openReason.id}")
                    getCardsOfCompilationUseCase(openReason.id)
                }

                OpenReason.OpenFavourites -> {
                    getCardsByTopicsUseCase(it)
                }
            }
        }.onEach { list ->
            Log.d("Main", list.joinToString(", "))
            _state.update { previous ->
                if (previous is FavouritesScreenState.Loaded) {
                    previous.copy(cards = list)
                } else FavouritesScreenState.Loaded(
                    cards = list,
                    compilations = listOf()
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun subscribeQueryAndTypes() {
        _queryCards
            .onEach { query ->
                _state.update { prev ->
                    if (prev is FavouritesScreenState.Loaded) {
                        prev.copy(queryCards = query)
                    } else prev
                }
            }.flatMapLatest { query ->
                _state.filterIsInstance<FavouritesScreenState.Loaded>().map {
                    it.selectedTypes
                }.map { list ->
                    list.map {
                        it.type
                    }
                }.flatMapLatest {
                    when (openReason) {
                        is OpenReason.OpenCardsOfCompilation -> {
                            getCardsOfCompilationUseCase(openReason.id)
                        }

                        OpenReason.OpenFavourites -> {
                            getCardsByQueryAndTopicsUseCase(query, it)
                        }
                    }

                }.onEach { list ->
                    Log.d("Main", list.joinToString(", "))
                    _state.update { prev ->
                        if (prev is FavouritesScreenState.Loaded) {
                            prev.copy(cards = list)
                        } else FavouritesScreenState.Loaded(
                            cards = list,
                            compilations = listOf()
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun subscribeCompilations() {
        _queryCompilations.onEach { query ->
            _state.update { prev ->
                if (prev is FavouritesScreenState.Loaded) {
                    prev.copy(queryCompilations = query)
                } else prev
            }
        }
            .debounce(300)
            .flatMapLatest { query ->
                if (query.isEmpty()) {
                    getAllCompilationsUseCase()
                } else {
                    searchCompilationUseCase(query)
                }
            }
            .onEach { compilations ->
                _state.update { previous ->
                    if (previous is FavouritesScreenState.Loaded) {
                        previous.copy(compilations = compilations)
                    } else {
                        FavouritesScreenState.Loaded(compilations = compilations)
                    }
                }
            }
            .launchIn(viewModelScope)
    }


    sealed interface FavouritesScreenState {

        data object Initial : FavouritesScreenState

        data object Loading : FavouritesScreenState

        data class Error(val message: String) : FavouritesScreenState

        data class Loaded(
            val title: String = "",
            val cards: List<Card> = listOf(),
            val queryCards: String = "",
            val queryCompilations: String = "",
            val filterTypes: Map<Type, Boolean> = mapOf(
                Type.THESIS to true,
                Type.IDEA to true,
                Type.CONCEPT to true
            ),
            val compilations: List<Compilation> = listOf()
        ) : FavouritesScreenState {

            val selectedTypes
                get() = filterTypes.filter {
                    it.value
                }.map {
                    it.key
                }

        }
    }

    sealed interface FavouritesCommand {

        data class InputQuerySearchCards(val query: String) : FavouritesCommand
        data class InputQuerySearchCompilations(val query: String) : FavouritesCommand
        data class RemoveFromFavourites(
            val cardId: String,
        ) : FavouritesCommand

        data class ToggleType(val type: Type) : FavouritesCommand


    }


    @AssistedFactory
    interface CardsFactory {

        fun create(
            @Assisted("openReason") openReason: OpenReason,
        ): FavouritesViewModel

    }

}

sealed interface OpenReason {

    data object OpenFavourites : OpenReason

    data class OpenCardsOfCompilation(val id: Int) : OpenReason

}