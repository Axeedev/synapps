package com.example.synapps.presentation.navigation

import CardsOfCompilationScreen
import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.synapps.R
import com.example.synapps.presentation.screens.books.BooksScreen
import com.example.synapps.presentation.screens.cards.CardsScreen
import com.example.synapps.presentation.screens.favourites.FavouritesScreen
import com.example.synapps.presentation.screens.main.MainScreen
import com.example.synapps.presentation.screens.profile.ProfileScreen


@Composable
fun BottomBar(
    navController: NavController,
    barItems: List<NavigationItem> = items
) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.onBackground,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        barItems.forEach { item ->
            val itemIsSelected = currentDestination?.hierarchy?.any {
                it.route == item.route
            } == true

            NavigationBarItem(
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.background,
                    unselectedIconColor = MaterialTheme.colorScheme.onSecondary,
                    indicatorColor = MaterialTheme.colorScheme.onBackground
                ),
                selected = itemIsSelected,
                onClick = {
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = "Icon of bottom bar item"
                    )
                }
            )
        }

    }
}

private val items: List<NavigationItem> = listOf(
    NavigationItem(Screen.MainScreen.route, R.drawable.group_share),
    NavigationItem(Screen.Books.route, R.drawable.book),
    NavigationItem(Screen.Saved.route, R.drawable.saved),
    NavigationItem(Screen.Profile.route, R.drawable.person),
)

data class NavigationItem(
    val route: String,
    val icon: Int
)

@Composable
fun RootNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("main") {
            MainNavigation(rootNavController = navController)
        }
        composable(
            route = "cards/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(200),
                    initialOffset = {
                        it / 2
                    }
                )
            }
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")!!
            CardsScreen(
                bookId = id,
                onBackClicked = { navController.popBackStack() }
            )
        }
        composable(
            route = "compilations_with_cards/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            CardsOfCompilationScreen(
                compilationId = it.arguments?.getInt("id")?.toInt() ?: 0,
                paddingValues = PaddingValues()
            ) {
                navController.popBackStack()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(rootNavController: NavHostController) {
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(navController = bottomNavController) },

        ) { paddingValues ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.MainScreen.route,
        ) {
            composable(
                route = Screen.MainScreen.route
            ) {
                MainScreen()
            }
            composable(
                Screen.Books.route,
            ) {
                BooksScreen(
                    modifier = Modifier.padding(
                        PaddingValues(
                            top = paddingValues.calculateBottomPadding(),
                            bottom = paddingValues.calculateBottomPadding()
                        )
                    ),
                    onFabClicked = {},
                    onBookClicked = { bookId ->
                        rootNavController.navigate("cards/$bookId")
                    }
                )
            }

            composable(
                route = Screen.Saved.route,
            ) {
                FavouritesScreen(
                    modifier = Modifier,
                    paddingValues = PaddingValues(
                        bottom = paddingValues.calculateBottomPadding()
                    ),
                    onCompilationClick = {
                        Log.d("MainNav", "$it")
                        rootNavController.navigate("compilations_with_cards/$it")
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen()
            }

        }
    }
}
