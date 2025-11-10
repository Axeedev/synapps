package com.example.synapps.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.synapps.presentation.navigation.RootNavHost
import com.example.synapps.presentation.screens.fragments.BookNotLoadedScreen
import com.example.synapps.presentation.screens.fragments.LostConnectionScreen
import com.example.synapps.presentation.screens.fragments.UnableToProcessBookScreen
import com.example.synapps.presentation.ui.theme.SynappsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SynappsTheme {

                UnableToProcessBookScreen()
            }
        }
    }
}