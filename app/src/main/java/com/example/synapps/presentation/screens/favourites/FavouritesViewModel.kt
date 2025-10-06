package com.example.synapps.presentation.screens.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.usecases.ChangeFavouriteStateUseCase
import com.example.synapps.domain.usecases.GetFavouriteCardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val getFavouriteCardsUseCase: GetFavouriteCardsUseCase,
    private val changeFavouriteStateUseCase: ChangeFavouriteStateUseCase
) : ViewModel() {

    private val _query: MutableStateFlow<String> = MutableStateFlow("")
    private val _state : MutableStateFlow<FavouritesScreenState> = MutableStateFlow(
        FavouritesScreenState.Initial
    )






    sealed interface FavouritesScreenState{

        data object Initial : FavouritesScreenState

        data object Loading : FavouritesScreenState

        data class Loaded(
            val query: String,
            val favouriteCards: List<Card>
        ) : FavouritesScreenState
    }

}