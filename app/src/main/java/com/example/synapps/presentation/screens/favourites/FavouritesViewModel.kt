package com.example.synapps.presentation.screens.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Type
import com.example.synapps.domain.usecases.ChangeFavouriteStateUseCase
import com.example.synapps.domain.usecases.GetCardsByTopicsUseCase
import com.example.synapps.domain.usecases.GetFavouriteCardsUseCase
import com.example.synapps.domain.usecases.SearchCardsByQueryUseCase
import com.example.synapps.presentation.screens.cards.CardsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val getFavouriteCardsUseCase: GetFavouriteCardsUseCase,
    private val changeFavouriteStateUseCase: ChangeFavouriteStateUseCase,
    private val getCardsByTopicsUseCase: GetCardsByTopicsUseCase,
    private val searchCardsByQueryUseCase: SearchCardsByQueryUseCase
) : ViewModel() {

    private val _state: MutableStateFlow<FavouritesScreenState> = MutableStateFlow(
        FavouritesScreenState.Loaded()
    )
    val state
        get() = _state.asStateFlow()

    private val _query = MutableStateFlow("")

    init {
        _query.onEach { query ->
            _state.update { prev ->
                if (prev is FavouritesScreenState.Loaded) {
                    prev.copy(query = query)
                } else prev
            }
        }
            .flatMapLatest { query ->
                if (query.isEmpty()) {
                    getFavouriteCardsUseCase()
                } else {
                    searchCardsByQueryUseCase(query)
                }.onEach { list ->
                    _state.update { prev ->
                        if (prev is FavouritesScreenState.Loaded) {
                            prev.copy(favouriteCards = list)
                        } else prev
                    }
                }
            }.launchIn(viewModelScope)

        _state.filterIsInstance<FavouritesScreenState.Loaded>().map {
            it.selectedTypes
        }.distinctUntilChanged().map { list ->
            list.map {
                it.type
            }
        }.flatMapLatest {
            getCardsByTopicsUseCase(it).onEach {list ->
                _state.update { previous ->
                    if (previous is FavouritesScreenState.Loaded){
                        previous.copy(favouriteCards = list)
                    }else previous
                }
            }
        }.launchIn(viewModelScope)


    }

    fun processCommand(command: FavouritesCommand) {
        when (command) {
            is FavouritesCommand.InputQuery -> {
                _query.value = command.query
            }

            is FavouritesCommand.RemoveFromFavourites -> {
                viewModelScope.launch {
                    changeFavouriteStateUseCase(command.cardId, command.isFavourite)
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
        }
    }


    sealed interface FavouritesScreenState {

        data object Initial : FavouritesScreenState

        data class Loading(
            val query: String
        ) : FavouritesScreenState

        data class Loaded(
            val favouriteCards: List<Card> = listOf(),
            val query: String = "",
            val filterTypes: Map<Type, Boolean> = mapOf(
                Type.THESIS to true,
                Type.IDEA to true,
                Type.CONCEPT to true
            ),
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

        data class InputQuery(val query: String) : FavouritesCommand

        data class RemoveFromFavourites(
            val cardId: String,
            val isFavourite: Boolean
        ) : FavouritesCommand

        data class ToggleType(val type: Type) : FavouritesCommand

    }

}