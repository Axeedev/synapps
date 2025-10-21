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
    object CompilationsWithCards : Screen("compilations_with_cards/{id}"){
        fun createRoute(id: Int) = "compilations_with_cards/{id}"
    }
    object Compilations : Screen("compilations")
    object CreateCompilation : Screen("create_compilation")
}

sealed class FavouritesScreen(
    val route: String
){

    object FavouriteCards : FavouritesScreen("favourite_cards")
    object Compilations : FavouritesScreen("all_compilations")
}

enum class FavouritesTabs(
    val screen: FavouritesScreen,
    val label: String
){
    COMPILATIONS(FavouritesScreen.Compilations, "Подборки"),
    FAVOURITE_CARDS(FavouritesScreen.FavouriteCards, "Карточки")
}