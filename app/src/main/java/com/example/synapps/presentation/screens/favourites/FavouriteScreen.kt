@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.synapps.presentation.screens.favourites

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.synapps.R
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Type
import com.example.synapps.utils.toFirstUppercase
import com.example.synapps.utils.toReadableCardFormat

@Composable
fun FavouritesScreen(
    viewModel: FavouritesViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsState()
    val currentState = state



    when (currentState) {
        FavouritesViewModel.FavouritesScreenState.Initial -> {

        }

        is FavouritesViewModel.FavouritesScreenState.Loaded -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Сохранённые"
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(MaterialTheme.colorScheme.background)
                    )
                }
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = paddingValues
                ) {
                    item {

                        SearchField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            value = currentState.query
                        ) {
                            viewModel.processCommand(
                                FavouritesViewModel.FavouritesCommand.InputQuery(
                                    it
                                )
                            )
                        }
                        Spacer(Modifier.size(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentState.filterTypes.forEach {(type, isSelected) ->
                                FilterChip(
                                    modifier = Modifier,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.background,
                                        labelColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background,
                                        selectedContainerColor = when(type) {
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
                                        viewModel.processCommand(
                                            FavouritesViewModel.FavouritesCommand.ToggleType(type)
                                        )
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
                    items(currentState.favouriteCards, key = { it.id }) { card ->
                        TestCard(
                            card = card,
                            onDeleteCardClicked = {
                                viewModel.processCommand(
                                    FavouritesViewModel.FavouritesCommand.RemoveFromFavourites(
                                        card.id,
                                        card.isFavourite
                                    )
                                )
                            }
                        )
                    }
                }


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
                type = card.type
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, bottom = 16.dp)
                    .weight(1f)
            ) {
                Spacer(modifier = Modifier.size(16.dp))
                card.context.toReadableCardFormat(33).forEach {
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
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Удалить")
                        },
                        onClick = {
                            onDeleteCardClicked.invoke(card)
                            expanded = !expanded
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text("Поделиться")
                        },
                        onClick = {
                            expanded = !expanded
                        }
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
        shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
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
                text = "Search",
                color = Color(0XFF838388)
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.search_24px),
                contentDescription = "search text",
                tint = Color(0XFF838388)
            )
        }
    )
}