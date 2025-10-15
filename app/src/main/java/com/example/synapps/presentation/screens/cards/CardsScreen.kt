package com.example.synapps.presentation.screens.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.synapps.utils.toReadableCardFormat
import com.spartapps.swipeablecards.state.SwipeableCardsState
import com.spartapps.swipeablecards.state.rememberSwipeableCardsState
import com.spartapps.swipeablecards.ui.SwipeableCardDirection
import com.spartapps.swipeablecards.ui.SwipeableCardsFactors
import com.spartapps.swipeablecards.ui.lazy.LazySwipeableCards
import com.spartapps.swipeablecards.ui.lazy.items
import kotlinx.coroutines.launch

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
    val currentState = screenState.value

    when (currentState) {
        CardsViewModel.ScreenState.Initial -> {

        }

        is CardsViewModel.ScreenState.Loaded -> {

            val state = rememberSwipeableCardsState(
                initialCardIndex = 0,
                itemCount = { currentState.cards.size }
            )

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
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
                    CenterTopBar(
                        onBackClicked = onBackClicked
                    )
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState)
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
                    Cards(
                        state = state,
                        customFactors = customFactors,
                        cards = currentState.cards,
                        onSwipeRight = {card, direction, index ->
                            viewModel.processCommand(
                                CardsViewModel.CardsScreenCommand.SwipeCard(
                                    direction, card, index)
                            )
                        },
                        showSnackBar = { scope.launch { snackbarHostState.showSnackbar("Snackbar") } }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    BottomPanel(
                        currentIndex = currentState.currentCardIndex,
                        listSize = currentState.size,
                        alreadySaved = if (state.currentCardIndex < currentState.size)
                            currentState.cards[state.currentCardIndex % currentState.size].isFavourite
                        else false,
                    )
                }
            }
        }

        CardsViewModel.ScreenState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onBackground
                )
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
            .graphicsLayer {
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
                    containerColor = when (card.type) {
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
            card.context.toReadableCardFormat(33).forEach {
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
    listSize: Int,
    alreadySaved: Boolean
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

        if (alreadySaved) {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color(0xFF9B60E8),
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {}) {
                Icon(
                    modifier = Modifier
                        .padding(all = 16.dp),
                    painter = painterResource(R.drawable.bookmark_saved),
                    contentDescription = "already saved card"
                )
            }
        } else {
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterTopBar(
    modifier: Modifier = Modifier,
    onBackClicked: () -> Unit,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        navigationIcon = {
            Icon(
                modifier = Modifier
                    .padding(
                        start = 16.dp
                    )
                    .clip(CircleShape)
                    .clickable { onBackClicked.invoke() },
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

@Composable
fun Cards(
    modifier: Modifier = Modifier,
    state: SwipeableCardsState,
    customFactors: SwipeableCardsFactors,
    cards: List<Card>,
    onSwipeRight: (Card, SwipeableCardDirection, Int) -> Unit,
    showSnackBar:  () -> Unit,
){
    LazySwipeableCards(
        modifier = modifier
            .padding(start = 24.dp, end = 24.dp),
        state = state,
        factors = customFactors,
        onSwipe = { card, direction ->
            when (direction) {
                SwipeableCardDirection.Right -> {
                    onSwipeRight.invoke(card, direction, state.currentCardIndex)
                    showSnackBar.invoke()
                }

                SwipeableCardDirection.Left -> {

                }
            }
        }
    ) {


        items(cards) { card, index, offset ->

            TestCard(
                card = card
            )

        }
    }
}