package com.example.synapps.presentation.screens.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Compilation
import com.example.synapps.domain.entities.Type
import com.example.synapps.domain.usecases.DeleteFromFavouritesUseCase
import com.example.synapps.domain.usecases.GetAllCompilationsUseCase
import com.example.synapps.domain.usecases.GetCardsByQueryAndTopicsUseCase
import com.example.synapps.domain.usecases.GetCardsByTopicsUseCase
import com.example.synapps.domain.usecases.SearchCompilationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val deleteFromFavouritesUseCase: DeleteFromFavouritesUseCase,
    private val getCardsByTopicsUseCase: GetCardsByTopicsUseCase,
    private val getCardsByQueryAndTopicsUseCase: GetCardsByQueryAndTopicsUseCase,
    private val getAllCompilationsUseCase: GetAllCompilationsUseCase,
    private val searchCompilationUseCase: SearchCompilationUseCase
) : ViewModel() {

    private val _state: MutableStateFlow<FavouritesScreenState> = MutableStateFlow(
        FavouritesScreenState.Loaded()
    )
    val state
        get() = _state.asStateFlow()

    private val _queryCards = MutableStateFlow("")
    private val _queryCompilations = MutableStateFlow("")

    init {
        subscribeQueryAndTypes()
        subscribeSelectedTypes()
        subscribeCompilations()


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
            getCardsByTopicsUseCase(it).onEach { list ->
                _state.update { previous ->
                    if (previous is FavouritesScreenState.Loaded) {
                        previous.copy(favouriteCards = list)
                    } else FavouritesScreenState.Loaded(favouriteCards = list, compilations = listOf())
                }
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

                    getCardsByQueryAndTopicsUseCase(query, it)
                }
                    .onEach { list ->
                        _state.update { prev ->
                            if (prev is FavouritesScreenState.Loaded) {
                                prev.copy(favouriteCards = list)
                            } else FavouritesScreenState.Loaded(favouriteCards = list, compilations = listOf())
                        }
                    }
            }.launchIn(viewModelScope)
    }
    private fun subscribeCompilations(){
        _queryCompilations.onEach { query ->
            _state.update { prev ->
                if (prev is FavouritesScreenState.Loaded) {
                    prev.copy(queryCompilations = query)
                } else prev
            }
        }
            .debounce(300)
            .flatMapLatest{query ->
                if (query.isEmpty()){
                    getAllCompilationsUseCase()
                }else{
                    searchCompilationUseCase(query)
                }
            }
            .onEach {compilations ->
                _state.update { previous ->
                    if (previous is FavouritesScreenState.Loaded){
                        previous.copy(compilations = compilations)
                    }else{
                        FavouritesScreenState.Loaded(compilations = compilations)
                    }
                }
            }
            .launchIn(viewModelScope)
    }


    sealed interface FavouritesScreenState {

        data object Initial : FavouritesScreenState

        data object Loading : FavouritesScreenState

        data class Loaded(
            val favouriteCards: List<Card> = listOf(),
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

}