package com.example.synapps.presentation.screens.fragments

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.synapps.R

@Composable
fun BookNotLoadedScreen(modifier: Modifier = Modifier) {
    LostConnectionScreen(
        mainText = "Книга не была загружена",
        secondText = "Четыре соглашения. Тольтекская книга мудрости не загружена, повторите попытку",
        iconId = R.drawable.ic_book_not_loaded,
        button1Text = "Загрузить заново",
    )
}