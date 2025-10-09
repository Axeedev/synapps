package com.example.synapps.presentation.screens.cards

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.synapps.R
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Type
import com.example.synapps.presentation.other_icons.CustomIcons
import com.example.synapps.utils.toFirstUppercase
import com.spartapps.swipeablecards.state.rememberSwipeableCardsState
import com.spartapps.swipeablecards.ui.SwipeableCardDirection
import com.spartapps.swipeablecards.ui.SwipeableCardsFactors
import com.spartapps.swipeablecards.ui.lazy.LazySwipeableCards
import com.spartapps.swipeablecards.ui.lazy.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsScreen(
    modifier: Modifier = Modifier,
    bookId: String,
    viewModel: CardsViewModel = hiltViewModel(
        creationCallback = { factory: CardsViewModel.Factory ->
            factory.create(bookId)
        }
    ),
    onBackClicked: () -> Unit,

) {

    val screenState = viewModel.state.collectAsState()
    val stateValue = screenState.value

    when(stateValue){
        CardsViewModel.ScreenState.Initial -> {

        }
        is CardsViewModel.ScreenState.Loaded -> {

            val state = rememberSwipeableCardsState(
                initialCardIndex = 0,
                itemCount = { stateValue.cards.size }
            )

            Scaffold(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF4F2EF), Color(0xFFF6EEE4))
                        )
                    ),
                containerColor = Color.Transparent,
                contentColor = Color.Black,
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                        navigationIcon = {
                            Icon(
                                modifier = Modifier
                                    .padding(
                                        start = 16.dp
                                    )
                                    .clip(CircleShape)
                                    .clickable {onBackClicked.invoke()},
                                painter = painterResource(R.drawable.arrow_back_ios_),
                                contentDescription = "Go back"
                            )
                        },
                        title = {
                            Text(
                                text = "Book title",
                                fontSize = 12.sp,
                                color = Color(0xFF707070)
                            )
                        }
                    )
                }

            ) {


                Column(
                    Modifier.padding(it)
                ) {




                    Spacer(Modifier.weight(0.5f))
                    val customFactors = SwipeableCardsFactors(
                        cardOffsetCalculation = { index, state, properties ->
                            Offset(
                                x = 0f,
                                y = -index * 40f
                            )
                        }
                    )
                    LazySwipeableCards(
                        modifier = Modifier
                            .padding(start = 24.dp, end = 24.dp),
                        state = state,
                        factors = customFactors,
                        onSwipe = { card, direction ->
                            when (direction) {
                                SwipeableCardDirection.Right -> {
                                    viewModel.processCommand(
                                        CardsViewModel.CardsScreenCommand.SwipeCard(
                                            direction = CardsViewModel.Direction.RIGHT,
                                            card = card,
                                            index = state.currentCardIndex
                                        )
                                    )
                                }

                                SwipeableCardDirection.Left -> {

                                }
                            }
                        }
                    ) {



                        items(stateValue.cards) { card, index, offset ->

                            TestCard(
                                card =  card
                            )
                            Log.d("CardsViewModel", card.toString())

                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    BottomPanel(
                        currentIndex = stateValue.currentCardIndex,
                        listSize = stateValue.size
                    )
                }
            }
        }
    }
}


@Composable
fun TestCard(
    modifier: Modifier = Modifier,
    card: Card

) {
    ElevatedCard(
        modifier = modifier
            .graphicsLayer{
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(40.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when(card.type) {
                        Type.THESIS -> {
                            Color(0XFF708DEE)
                        }

                        Type.CONCEPT -> {
                            Color(0xFFB784C6)
                        }

                        Type.IDEA -> {
                            Color(0XFFE6A63F)
                        }
                    }
                )
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    text = card.type.type.toFirstUppercase(),
                    color = MaterialTheme.colorScheme.background,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.size(16.dp))
            card.context.chunked(28).forEach {
                Text(
                    text = it,
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.size(16.dp))
            Text(
                text = "© ${card.author}",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.tertiary
            )

            Text(
                text = card.bookTitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onTertiary
            )


        }
    }
}


@Composable
fun BottomPanel(
    modifier: Modifier = Modifier,
    currentIndex: Int,
    listSize: Int
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ElevatedCard(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable {}
        ) {
            Icon(
                modifier = Modifier
                    .padding(all = 16.dp),
                painter = painterResource(R.drawable.downloadicon),
                tint = Color(0xFFBEBEBE),
                contentDescription = ""
            )
        }
        Text(
            modifier = Modifier
                .align(Alignment.CenterVertically),
            text = "$currentIndex/$listSize"
        )

        ElevatedCard(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable {}) {
            Icon(
                modifier = Modifier
                    .padding(all = 16.dp),
                imageVector = CustomIcons.Bookmark,
                tint = Color(0xFFBEBEBE),
                contentDescription = ""
            )
        }


    }
}


