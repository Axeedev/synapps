package com.example.synapps.presentation.screens.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.synapps.R
import com.example.synapps.presentation.other_icons.CustomIcons

@Composable
fun MainScreen(
    onBooksClicked: () -> Unit,
    onProfileClicked: () -> Unit,
    onFavouriteClicked: () -> Unit,
) {

    val screens = listOf(
        R.drawable.group_share,
        R.drawable.book,
        CustomIcons.Bookmark,
        R.drawable.person
    )
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.secondary
            ) {
                screens.forEachIndexed { index, string ->
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSecondary
                       ),
                        selected = selected == index,
                        onClick = {
                            selected = index
                        },
                        icon = {
                            when (index) {
                                0 -> {
                                    Icon(
                                        modifier = Modifier.size(35.dp)
                                            .clickable{

                                            },
                                        painter = painterResource(R.drawable.group_share),
                                        contentDescription = ""
                                    )
                                }

                                1 -> {
                                    Icon(
                                        modifier = Modifier.size(35.dp).clickable{
                                            onBooksClicked.invoke()
                                        },
                                        painter = painterResource(R.drawable.book),
                                        contentDescription = ""
                                    )
                                }
                                2 -> {
                                    Icon(
                                        modifier = Modifier.size(35.dp)
                                            .clickable{onFavouriteClicked.invoke()},
                                        imageVector = CustomIcons.Bookmark,
                                        contentDescription = ""
                                    )
                                }

                                3 -> {
                                    Icon(
                                        modifier = Modifier.size(35.dp),
                                        painter = painterResource(R.drawable.person),
                                        contentDescription = ""
                                    )
                                }
                            }
                        }
                    )
                }
            }

        }
    ) {paddingValues ->

    }
}

@Composable
@Preview
fun Show() {
}