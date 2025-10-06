package com.example.synapps.presentation.navigation

sealed class Screen(
    val route: String) {

    object MainScreen : Screen("main")
    object Books : Screen("books")
    object Saved : Screen("saved")
    object Profile : Screen("profile")
    object Cards : Screen("cards/{id}"){
        fun createRoute(id: String) = "cards/$id"
    }
}