package com.example.presentation.screens.fragments

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.presentation.R


@Composable
fun UnableToProcessBookScreen(
    modifier: Modifier = Modifier
){
    LostConnectionScreen(
        mainText = "Не удалось обработать книгу",
        secondText = "Повторите попытку позже или обратитесь в поддержку",
        iconId = R.drawable.ic_unable_to_process_book,
        button1Text = "Повторить",
        button2Text = "Копировать лог"
    )
}