@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.presentation.screens.favourites

import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.entities.Type
import com.example.presentation.R
import com.example.presentation.navigation.FavouritesScreen
import com.example.presentation.navigation.FavouritesTabs
import com.example.presentation.screens.favourites.FavouritesViewModel.FavouritesCommand.*
import com.example.presentation.utils.toFirstUppercase
import com.example.presentation.utils.toReadableCardFormat

@Composable
fun FavouritesScreen(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues,
    viewModel: FavouritesViewModel = hiltViewModel(
        creationCallback = { factory: FavouritesViewModel.CardsFactory ->
            factory.create(OpenReason.OpenFavourites)
        }
    ),
    onCompilationClick: (Int) -> Unit
) {
    val state by viewModel.state.collectAsState()
    when (val currentState = state) {
        FavouritesViewModel.FavouritesScreenState.Initial -> {

        }
        is FavouritesViewModel.FavouritesScreenState.Loaded -> {

            val navController = rememberNavController()
            val startDestination = FavouritesScreen.Compilations.route
            var selected by rememberSaveable { mutableIntStateOf(0) }
            Column(modifier = Modifier.padding(paddingValues)) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Сохранённые",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(Color.Transparent)
                )
                SecondaryTabRow(
                    selectedTabIndex = selected,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(9.dp)),
                    containerColor = Color(0xFFEEEEEF),
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            color = Color.Transparent
                        )
                    },
                    divider = {
                        HorizontalDivider(
                            color = Color.Transparent
                        )
                    }
                ) {
                    FavouritesTabs.entries.forEachIndexed { index, tab ->
                        Tab(
                            modifier = Modifier
                                .sizeIn(maxHeight = 32.dp)
                                .padding(
                                    horizontal = 3.dp,
                                    vertical = 3.dp
                                )
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    color = if (selected == index) MaterialTheme.colorScheme.background
                                    else Color(0xFFEEEEEF)
                                )
                            ,
                            selected = selected == index,
                            onClick = {
                                navController.navigate(tab.screen.route)
                                selected = index
                            },
                            text = {
                                Text(
                                    text = tab.label,
                                    color = Color.Black,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            selectedContentColor = Color.Transparent,
                            unselectedContentColor = Color.Transparent,
                            )
                    }
                }
                FavouritesNavGraph(
                    modifier = Modifier,
                    navController = navController,
                    startDestination = startDestination,
                    value = currentState.queryCompilations,
                    onValueChange = {
                        viewModel.processCommand(
                            InputQuerySearchCompilations(
                                it
                            )
                        )
                    },
                    compilations = currentState.compilations,
                    onCompilationClick = {
                        onCompilationClick.invoke(it)
                    },
                    query = currentState.queryCards,
                    onQueryChange = {
                        viewModel.processCommand(
                            InputQuerySearchCards(
                                it
                            )
                        )
                    },
                    filterTypes = currentState.filterTypes,
                    onTypeClick = {
                        viewModel.processCommand(
                            ToggleType(
                                it
                            )
                        )
                    },
                    paddingValues = paddingValues,
                    favoriteCards = currentState.cards,
                    onDeleteCardClicked = {
                        viewModel.processCommand(
                            RemoveFromFavourites(
                                it.id
                            )
                        )
                    },
                )
            }

        }

        is FavouritesViewModel.FavouritesScreenState.Loading -> {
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

        is FavouritesViewModel.FavouritesScreenState.Error -> TODO()
    }
}


@Composable
fun TestCard(
    modifier: Modifier = Modifier,
    card: Card,
    onDeleteCardClicked: (Card) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = modifier
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            LeftSign(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .sizeIn(minHeight = 15.dp, minWidth = 8.dp)
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)),
                type = Type.CONCEPT
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, bottom = 16.dp)
                    .weight(1f)
            ) {
                Spacer(modifier = Modifier.size(16.dp))
                card.content.toReadableCardFormat(33).forEach {
                    Text(
                        text = it.trim(),
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.size(16.dp))
                Text(
                    text = "© ${card.author}",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.size(16.dp))
                Text(
                    text = card.bookTitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onTertiary
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 16.dp, end = 16.dp)
            ) {
                Icon(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            expanded = !expanded
                        },
                    painter = painterResource(R.drawable.more_horiz),
                    contentDescription = "more options,",
                    tint = Color(0xFF33363F)
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 0.3.dp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Удалить")
                        },
                        onClick = {
                            onDeleteCardClicked.invoke(card)
                            expanded = !expanded
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    DropdownMenuItem(
                        text = {
                            Text("Поделиться")
                        },
                        onClick = {
                            expanded = !expanded
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun LeftSign(
    modifier: Modifier = Modifier,
    type: Type
) {
    Card(
        modifier = modifier
            .background(
                when (type) {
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
            ),
        shape = RoundedCornerShape(
            topEnd = 16.dp,
            bottomEnd = 16.dp
        ),
        colors = CardDefaults.cardColors(
            contentColor = Color.Transparent,
            containerColor = Color.Transparent
        )
    ) {

    }
}

@Composable
fun SearchField(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        modifier = modifier,
        value = value,
        onValueChange = { onValueChange.invoke(it) },
        colors = TextFieldDefaults.colors(
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            focusedContainerColor = Color(0xFFEEEEEF),
            unfocusedContainerColor = Color(0xFFEEEEEF),
            cursorColor = Color(0XFF838388),
        ),
        textStyle = TextStyle(color = MaterialTheme.colorScheme.onBackground),
        label = {
            Text(
                text = label,
                color = Color(0XFF838388)
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.search),
                contentDescription = "search text",
                tint = Color(0XFF222222)
            )
        }
    )
}

@Composable
fun FilterChips(
    modifier: Modifier = Modifier,
    filterTypes: Map<Type, Boolean>,
    onTypeClick: (Type) -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filterTypes.forEach { (type, isSelected) ->
            FilterChip(
                modifier = Modifier,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    labelColor = MaterialTheme.colorScheme.onBackground,
                    selectedLabelColor = MaterialTheme.colorScheme.background,
                    selectedContainerColor = when (type) {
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
                ),
                shape = RoundedCornerShape(48.dp),
                selected = isSelected,
                onClick = {
                    onTypeClick.invoke(type)
                },
                label = {
                    Text(
                        modifier = Modifier
                            .padding(vertical = 8.dp),
                        text = type.type.toFirstUppercase()
                    )
                }
            )
        }
    }
}

@Composable
fun AllCards(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    filterTypes: Map<Type, Boolean>,
    onTypeClick: (Type) -> Unit,
    favouriteCards: List<Card>,
    onDeleteCardClicked: (Card) -> Unit,
    paddingValues: PaddingValues
) {
    var s by remember { mutableStateOf(query) }
    Log.d("subscribe in fun", s )
    LazyColumn(
        modifier = modifier.padding(start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Spacer(Modifier.size(16.dp))
            SearchField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(10.dp)),
                value = s,
                label = "Search"
            ) {
                s = it
                onQueryChange.invoke(s)
            }
        }
        item {
            FilterChips(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                filterTypes = filterTypes,
            ) {
                onTypeClick.invoke(it)
            }
            Spacer(Modifier.size(8.dp))
        }
        items(favouriteCards,
            key = {
                it.id
            }
        ) { card ->
            TestCard(
                card = card,
                onDeleteCardClicked = {
                    onDeleteCardClicked.invoke(it)
                }
            )
        }
        item {
            Spacer(Modifier.size(40.dp))
        }
    }
}


@Composable
fun CompilationsScreen(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    compilations: List<Compilation>,
    paddingValues: PaddingValues,
    onCompilationClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp),
    ) {
        item {
            Spacer(
                Modifier.size(16.dp)
            )
            SearchField(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp)),
                value = value,
                label = "Найти подборку"
            ) {
                onValueChange.invoke(it)
            }
            Spacer(Modifier.size(8.dp))
        }
        items(compilations, key = { it.id }) {
            CompilationCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp)),
                compilation = it
            ) {
                onCompilationClick.invoke(it.id)
            }
        }

    }

}

@Composable
fun CompilationCard(
    modifier: Modifier = Modifier,
    compilation: Compilation,
    onCompilationClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable {
                onCompilationClick.invoke()
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = compilation.name,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                modifier = Modifier.weight(0.2f),
                text = "${compilation.compilationSize}",
                color = Color(0xFF8A8A8E)
            )
        }

        HorizontalDivider(
            Modifier
                .padding(start = 16.dp, end = 16.dp),
            thickness = 1.dp
        )
    }
}

@Composable
fun FavouritesNavGraph(
    modifier: Modifier,
    navController: NavHostController,
    startDestination: String,
    value: String,
    onValueChange: (String) -> Unit,
    compilations: List<Compilation>,
    onCompilationClick: (Int) -> Unit,
    paddingValues: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    filterTypes: Map<Type, Boolean>,
    onTypeClick: (Type) -> Unit,
    favoriteCards: List<Card>,
    onDeleteCardClicked: (Card) -> Unit
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        composable(
            route = startDestination,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(200),
                    initialOffset = { it / 2 }
                )
            },
        ) {
            CompilationsScreen(
                value = value,
                onValueChange = onValueChange,
                compilations = compilations,
                paddingValues = paddingValues,
                onCompilationClick = onCompilationClick
            )
        }
        composable(
            route = FavouritesScreen.FavouriteCards.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(200),
                    initialOffset = {
                        it / 2
                    }
                )
            }
        ) {
            AllCards(
                query = query,
                onQueryChange = onQueryChange,
                filterTypes = filterTypes,
                onTypeClick = onTypeClick,
                favouriteCards = favoriteCards,
                onDeleteCardClicked = onDeleteCardClicked,
                paddingValues = paddingValues
            )
        }
    }

}








