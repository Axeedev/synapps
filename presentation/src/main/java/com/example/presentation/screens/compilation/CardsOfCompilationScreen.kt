@file:OptIn(ExperimentalMaterial3Api::class)

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.presentation.R
import com.example.presentation.screens.favourites.AllCards
import com.example.presentation.screens.favourites.FavouritesViewModel
import com.example.presentation.screens.favourites.FavouritesViewModel.FavouritesCommand.*
import com.example.presentation.screens.favourites.OpenReason


@Composable
fun CardsOfCompilationScreen(
    modifier: Modifier = Modifier,
    compilationId: Int,
    viewModel: FavouritesViewModel = hiltViewModel(
        creationCallback = {factory: FavouritesViewModel.CardsFactory ->
            factory.create(OpenReason.OpenCardsOfCompilation(compilationId))
        }
    ),
    paddingValues: PaddingValues,
    onBackClick: () -> Unit
){
    val state = viewModel.state.collectAsState()
    when(val currentState = state.value){
        FavouritesViewModel.FavouritesScreenState.Initial -> {


        }
        is FavouritesViewModel.FavouritesScreenState.Loaded -> {
            Column {
                CenterAlignedTopAppBar(

                    title = {
                        Text(
                            text = currentState.title,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    navigationIcon = {
                        Icon(
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onBackClick.invoke()
                                },
                            painter = painterResource(R.drawable.arrow_back_ios_new_24px),
                            contentDescription = "go back"
                        )
                    }
                )

                AllCards(
                    modifier = Modifier.fillMaxSize(),
                    query = currentState.queryCards,
                    onQueryChange = {
                        viewModel.processCommand(
                            InputQuerySearchCards(it)
                        )
                    },
                    filterTypes = currentState.filterTypes,
                    onTypeClick = {
                        viewModel.processCommand(
                            ToggleType(it)
                        )
                    },
                    favouriteCards = currentState.cards,
                    onDeleteCardClicked = {
                        viewModel.processCommand(RemoveFromFavourites(it.id))
                    },
                    paddingValues = paddingValues,
                )
            }


        }
        FavouritesViewModel.FavouritesScreenState.Loading -> {


        }

        is FavouritesViewModel.FavouritesScreenState.Error -> {
            
        }
    }
}