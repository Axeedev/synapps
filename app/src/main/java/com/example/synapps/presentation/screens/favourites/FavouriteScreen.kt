@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.synapps.presentation.screens.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.synapps.R
import com.example.synapps.domain.entities.Card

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
                    item{

                        SearchField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp)),
                            value = currentState.query
                        ) {
                            viewModel.processCommand(FavouritesViewModel.FavouritesCommand.InputQuery(it))
                        }
                        Spacer(Modifier.size(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ){
                            FilterChip(
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    labelColor = MaterialTheme.colorScheme.onBackground
                                ),
                                shape = RoundedCornerShape(48.dp),
                                selected = false,
                                onClick = {

                                },
                                label = {
                                    Text(
                                        text = "Цитата"
                                    )
                                }
                            )
                            FilterChip(
                                colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onBackground
                            ),
                                selected = false,
                                shape = RoundedCornerShape(48.dp),
                                onClick = {

                                },
                                label = {
                                    Text(
                                        text = "Тезис"
                                    )
                                }
                            )
                            FilterChip(colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onBackground
                            ),
                                selected = false,
                                shape = RoundedCornerShape(48.dp),
                                onClick = {

                                },
                                label = {
                                    Text(
                                        text = "Концепция"
                                    )
                                }
                            )
                        }

                    }
                    items(currentState.favouriteCards, key = { it.id }) { card ->
                        TestCard(
                            card = card
                        )
                    }
                }



            }
        }

        is FavouritesViewModel.FavouritesScreenState.Loading -> {

        }
    }


}


@Composable
fun TestCard(
    modifier: Modifier = Modifier,
    card: Card

    ) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            LeftSign()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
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
                    fontSize = 18.sp
                )
                Text(
                    text = card.bookTitle,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .padding(all = 16.dp)
            ){
                Icon(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable{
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
                        text= {
                            Text("Удалить")
                        },
                        onClick = {
                            expanded = !expanded
                        }
                    )
                    DropdownMenuItem(
                        text= {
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

) {
    Card(
        modifier = Modifier
            .padding(top = 36.dp)
            .sizeIn(minHeight = 15.dp, minWidth = 8.dp)
            .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
            .background(Color(0xFFB784C6)),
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
        onValueChange = {onValueChange.invoke(it)},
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
                "Search",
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