package com.example.synapps.presentation.screens.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.usecases.ChangeFavouriteStateUseCase
import com.example.synapps.domain.usecases.GetCardsByTopicsUseCase
import com.example.synapps.domain.usecases.GetFavouriteCardsUseCase
import com.example.synapps.domain.usecases.SearchCardsByQueryUseCase
import com.example.synapps.presentation.screens.cards.CardsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject


@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val getFavouriteCardsUseCase: GetFavouriteCardsUseCase,
    private val changeFavouriteStateUseCase: ChangeFavouriteStateUseCase,
    private val getCardsByTopicsUseCase: GetCardsByTopicsUseCase,
    private val searchCardsByQueryUseCase: SearchCardsByQueryUseCase
) : ViewModel() {

    private val _state : MutableStateFlow<FavouritesScreenState> = MutableStateFlow(
        FavouritesScreenState.Loaded()
    )
    val state
        get() = _state.asStateFlow()

    private val _query = MutableStateFlow("")

    init {
        _query.onEach { query ->
            _state.update { prev ->
                if (prev is FavouritesScreenState.Loaded){
                    prev.copy(query = query)
                }else prev
            }
        }
            .flatMapLatest { query ->
            if (query.isEmpty()){
                getFavouriteCardsUseCase()
            }else{
                searchCardsByQueryUseCase(query)
            }.onEach { list ->
                _state.update { prev ->
                    if (prev is FavouritesScreenState.Loaded){
                        prev.copy(favouriteCards =list)
                    }else prev
                }
            }
        }.launchIn(viewModelScope)
    }

    fun processCommand(command: FavouritesCommand){
        when(command) {
            is FavouritesCommand.InputQuery -> {
                _query.value = command.query
            }
        }
    }




    sealed interface FavouritesScreenState{

        data object Initial : FavouritesScreenState

        data class Loading(
            val query: String
        ) : FavouritesScreenState

        data class Loaded(
            val favouriteCards: List<Card> = listOf(),
            val query: String = "",
            val filters: Map<String, Boolean> = mapOf(),
        ) : FavouritesScreenState
    }

    sealed interface FavouritesCommand{

        data class InputQuery(val query: String) : FavouritesCommand

    }

}