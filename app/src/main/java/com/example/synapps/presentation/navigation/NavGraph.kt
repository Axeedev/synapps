package com.example.synapps.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.synapps.presentation.screens.books.BooksScreen
import com.example.synapps.presentation.screens.cards.CardsScreen
import com.example.synapps.presentation.screens.favourites.FavouritesScreen
import com.example.synapps.presentation.screens.main.MainScreen


@Composable
fun AppNavGraph() {
    val navHostController = rememberNavController()

    NavHost(
        navController = navHostController,
        startDestination = Screen.MainScreen.route
    ) {
        composable(Screen.MainScreen.route) {
            MainScreen(
                onBooksClicked = { navHostController.navigate(Screen.Books.route) },
                onProfileClicked = { navHostController.navigate(Screen.Profile.route) },
                onFavouriteClicked = { navHostController.navigate(Screen.Saved.route) },
            )
        }
        composable(Screen.Books.route) {
            BooksScreen(
                onFabClicked = {}, onBookClicked = {
                navHostController.navigate(Screen.Cards.createRoute(it))
            })
        }
        composable(Screen.Saved.route) {
            FavouritesScreen()
        }
        composable(Screen.Cards.route) {
            val id = it.arguments?.getString("id") ?: throw Exception("no id given")
            CardsScreen(
                bookId = id,
                onBackClicked = {
                    navHostController.popBackStack()
                }
            )
        }
        composable(Screen.Profile.route) {

        }
    }

}