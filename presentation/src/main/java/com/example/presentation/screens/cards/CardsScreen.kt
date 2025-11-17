package com.example.presentation.screens.cards

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.entities.Type
import com.example.presentation.R
import com.example.presentation.navigation.Screen
import com.example.presentation.other_icons.CustomIcons
import com.example.presentation.screens.favourites.SearchField
import com.example.presentation.utils.toFirstUppercase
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
    when (val currentState = screenState.value) {
        CardsViewModel.ScreenState.Initial -> {

        }

        is CardsViewModel.ScreenState.Loaded -> {

            val state = rememberSwipeableCardsState(
                initialCardIndex = 0,
                itemCount = { currentState.cards.size }
            )

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            var showBottomSheet by remember { mutableStateOf(false) }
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
                        onBackClicked = onBackClicked,
                        title = currentState.book.title
                    )
                },
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        snackbar = {
                            Snackbar(
                                modifier = Modifier
                                    .padding(bottom = 112.dp, start = 24.dp, end = 24.dp)
                                    .border(
                                        border = BorderStroke(1.dp, color = Color(0xFF9DC0EE)),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MaterialTheme.colorScheme.background,
                                contentColor = Color(0xFF2F3F53),
                                dismissAction = {
                                    Icon(
                                        modifier = Modifier
                                            .padding(end = 16.dp)
                                            .clip(CircleShape)
                                            .clickable {

                                            },
                                        painter = painterResource(R.drawable.ic_close),
                                        contentDescription = "cancel"
                                    )
                                },
                                dismissActionContentColor = Color(0xFF979FA9)
                            ) {
                                Text(
                                    text = "Сохранено в Новый раздел"
                                )
                            }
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
                    Cards(
                        state = state,
                        customFactors = customFactors,
                        cards = currentState.cards,
                        onSwipeRight = { card, direction, index ->
                            viewModel.processCommand(
                                CardsViewModel.CardsScreenCommand.SwipeCard(
                                    CardsViewModel.SwipeDirection.SwipeRight(card, index)
                                )
                            )
                        },
                        showSnackBar = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Card saved successfully")
                            }
                        },
                        onSwipeLeft = {index ->
                            viewModel.processCommand(
                                CardsViewModel.CardsScreenCommand.SwipeCard(
                                    CardsViewModel.SwipeDirection.SwipeLeft(index)
                                )
                            )
                        }
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    BottomPanel(
                        currentIndex = currentState.currentCardIndex,
                        listSize = currentState.size,
                        alreadySaved = if (state.currentCardIndex < currentState.size)
                            currentState.cards[state.currentCardIndex % currentState.size].isFavourite
                        else false,
                        onSaveCardClick = {
                            showBottomSheet = true
                        }
                    )
                    if (showBottomSheet) {
                        ModalBottomSheet(
                            onDismissRequest = {
                                showBottomSheet = false
                            },
                            sheetState = sheetState
                        ) {
                            val navController = rememberNavController()
                            NavHost(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                navController = navController,
                                startDestination = Screen.Compilations.route
                            ) {
                                composable(
                                    Screen.Compilations.route,
                                    sizeTransform = {
                                        SizeTransform(clip = false)
                                    },
                                ) {
                                    BottomSheetContent(
                                        compilations = currentState.compilations,
                                        onCreateCompilationClick = {
                                            navController.navigate(Screen.CreateCompilation.route)
                                        },
                                        onCheckedChange = {
                                            viewModel.processCommand(
                                                CardsViewModel.CardsScreenCommand.ToggleCompilation(
                                                    it
                                                )
                                            )
                                        },
                                        isButtonEnabled = currentState.isSaveCardButtonEnabled,
                                        onSaveButtonClick = {
                                            viewModel.processCommand(
                                                CardsViewModel.CardsScreenCommand.ClickSaveButton(
                                                    cardId = currentState.cards[currentState.currentCardIndex-1].id
                                                )
                                            )
                                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                                if (!sheetState.isVisible) {
                                                    showBottomSheet = false
                                                }
                                            }
                                        }
                                    )
                                }
                                composable(
                                    route = Screen.CreateCompilation.route,
                                    sizeTransform = {
                                        SizeTransform(clip = false)
                                    },

                                    ) {
                                    CreateCompilationScreen(
                                        isButtonEnabled = currentState.isCreateCompilationButtonEnabled,
                                        onNameTyping = {
                                            viewModel.processCommand(CardsViewModel.CardsScreenCommand.InputCompilationName(it))
                                        },
                                        onSaveClicked = { name ->
                                            viewModel.processCommand(
                                                CardsViewModel.CardsScreenCommand.CreateCompilation(
                                                    name
                                                )
                                            )
                                            navController.popBackStack()
                                        }
                                    ) {
                                        navController.popBackStack()
                                    }
                                }
                            }


                        }
                    }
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
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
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
//            card.context.toReadableCardFormat(33).forEach {
//                Text(
//                    text = it,
//                    fontSize = 20.sp
//                )
//            }

            repeat(8){
                Text("Very long text")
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
    alreadySaved: Boolean,
    onSaveCardClick: () -> Unit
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
                    .clickable { onSaveCardClick.invoke() }) {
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
                    .clickable { onSaveCardClick.invoke() }) {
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
    title: String,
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
                painter = painterResource(R.drawable.arrow_back_ios_new_24px),
                contentDescription = "Go back"
            )
        },
        title = {
            Text(
                text = title,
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
    onSwipeLeft: (Int) -> Unit,
    showSnackBar: () -> Unit,
) {
    LazySwipeableCards(
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp),
        state = state,
        factors = customFactors,
        onSwipe = { card, direction ->
            when (direction) {
                SwipeableCardDirection.Right -> {
                    onSwipeRight.invoke(card, direction, state.currentCardIndex)
                    showSnackBar.invoke()
                }

                SwipeableCardDirection.Left -> {
                    onSwipeLeft.invoke(state.currentCardIndex)
                }
            }
        }
    ) {


        items(cards) { card, index, offset ->
            val relativeIndex = index - state.currentCardIndex
            val isFront = relativeIndex == 0
            val isNext = relativeIndex == 1

            val baseScale = 0.76f
            val baseOffsetY = (-relativeIndex * 56).dp

            val targetScale = when {
                isFront -> 1f
                isNext -> 0.9f
                else -> baseScale
            }

            val targetOffsetY = when {
                isFront -> 0.dp
                isNext -> (-relativeIndex * 45).dp
                else -> baseOffsetY
            }

            val animatedScale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "scaleAnim"
            )

            val animatedOffsetY by animateDpAsState(
                targetValue = targetOffsetY,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "offsetAnim"
            )

            Box(
                modifier = Modifier
                    .graphicsLayer(
                        scaleX = animatedScale,
                        scaleY = animatedScale,
                        translationY = animatedOffsetY.value
                    )
            ) {
                TestCard(card = card)
            }

        }
    }
}

@Composable
fun BottomSheetContent(
    modifier: Modifier = Modifier,
    compilations: Map<Compilation, Boolean>,
    onCreateCompilationClick: () -> Unit,
    onCheckedChange: (Compilation) -> Unit,
    isButtonEnabled: Boolean,
    onSaveButtonClick: () -> Unit
) {
    Box {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Text(
                    text = "Сохранить",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Сохраняйте, чтобы прочесть вновь",
                    fontSize = 13.sp,
                    color = Color(0xFF8A8A8E)
                )
                Spacer(Modifier.size(16.dp))
            }
            item {
                SearchField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    value = "",
                    label = "Найти подборку"
                ) {
                }

            }
            item {
                Button(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color(0xFFEEEEEF),
                        contentColor = Color(0xFF007AFF),
                    ),
                    onClick = {
                        onCreateCompilationClick.invoke()
                    },
                    shape = RoundedCornerShape(40.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.add),
                        contentDescription = "create compilation"
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "Создать подборку",
                        fontSize = 15.sp
                    )
                }
            }

            if (compilations.isEmpty()) Log.d("Content", "size is 0")
            compilations.forEach { (compilation, isSelected) ->
                item {
                    CompilationWithCheckboxItem(
                        compilation = compilation,
                        isChecked = isSelected
                    ) {
                        onCheckedChange(compilation)
                    }
                }
            }
        }
        if (isButtonEnabled) {
            AnimateSaveButton(
                modifier = Modifier.align(Alignment.BottomCenter),
                onSaveButtonClick = onSaveButtonClick
            )
        }

    }

}


@Composable
fun CompilationWithCheckboxItem(
    modifier: Modifier = Modifier,
    compilation: Compilation,
    isChecked: Boolean,
    onCheckedChange: () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                modifier = Modifier,
                checked = isChecked,
                onCheckedChange = {
                    onCheckedChange.invoke()
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF007AFF),
                    checkmarkColor = MaterialTheme.colorScheme.background
                )
            )
            Text(
                text = compilation.name,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        HorizontalDivider(
            modifier = Modifier
                .align(Alignment.End)
                .width(330.dp),
            thickness = 1.dp
        )

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCompilationScreen(
    modifier: Modifier = Modifier,
    isButtonEnabled: Boolean,
    onNameTyping: (String) -> Unit,
    onSaveClicked: (String) -> Unit,
    onBackClicked: () -> Unit
) {
    var value by remember { mutableStateOf("") }
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {


        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clickable {
                        onBackClicked.invoke()
                    },
                painter = painterResource(R.drawable.arrow_back_ios_new_24px),
                tint = Color(0xFF007AFF),
                contentDescription = "go back"
            )
            Text(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp),
                text = "Назад",
                color = Color(0xFF007AFF),
                fontSize = 17.sp
            )
            Text(
                modifier = Modifier.align(Alignment.TopCenter),
                text = "Создать подборку",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.size(24.dp))
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp)),
            value = value,
            onValueChange = {
                value = it
                onNameTyping(value)
            },
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                cursorColor = Color(0XFF838388),
            ),
            textStyle = TextStyle(color = MaterialTheme.colorScheme.onBackground),
            label = {
                Text(
                    text = "Название подборки",
                    color = Color(0XFF838388),
                    fontSize = 17.sp
                )
            },
        )
        Spacer(Modifier.size(16.dp))
        ButtonCreateCompilation(
            modifier = Modifier.fillMaxWidth(),
            isButtonEnabled = isButtonEnabled,
            onSaveClicked = onSaveClicked,
            value = value,
        )
        Spacer(Modifier.size(24.dp))
    }
}

@Composable
fun ButtonCreateCompilation(
    modifier: Modifier = Modifier,
    isButtonEnabled: Boolean,
    onSaveClicked: (String) -> Unit,
    value: String
){

    Button(
        modifier = modifier,
        enabled = isButtonEnabled,
        shape = RoundedCornerShape(12.dp),
        onClick = { onSaveClicked.invoke(value) },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF007AFF),
            contentColor = MaterialTheme.colorScheme.background,
            disabledContainerColor = Color(0xFF007AFF).copy(alpha = 0.2f),
            disabledContentColor = MaterialTheme.colorScheme.background,
        )
    ) {
        Text(
            text = "Создать и сохранить подборку",
            fontSize = 17.sp
        )
    }
}

@Composable
fun SaveButton(
    onSaveButtonClick: () -> Unit
) {
    Button(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 40.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF007AFF),
            contentColor = MaterialTheme.colorScheme.background
        ),
        onClick = {
            onSaveButtonClick.invoke()
        }
    ) {
        Text("Сохранить карточку")
    }
}

@Composable
fun AnimateSaveButton(
    modifier: Modifier,
    onSaveButtonClick: () -> Unit
) {
    val state = remember {
        MutableTransitionState(false).apply {
            targetState = true
        }
    }
    AnimatedVisibility(
        modifier = modifier,
        visibleState = state,
        enter = fadeIn(animationSpec = tween(500)) + slideIn(
            animationSpec = tween(500),
            initialOffset = { IntOffset(0, it.height) }
        ),
        exit = fadeOut(animationSpec = tween(500)) + slideOut(
            animationSpec = tween(500),
            targetOffset = {
                IntOffset(0, it.height)
            }
        )
    ) {
        SaveButton(onSaveButtonClick = onSaveButtonClick)
    }
}


