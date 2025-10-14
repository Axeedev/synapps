package com.example.synapps.presentation.screens.books

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import android.net.Uri
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import com.example.synapps.R
import com.example.synapps.presentation.screens.books.BooksViewModel.BooksCommand.*
import com.example.synapps.presentation.screens.fragments.CardBook


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    modifier: Modifier = Modifier,
    onFabClicked: () -> Unit,
    onBookClicked: (String) -> Unit,
    viewModel: BooksViewModel = hiltViewModel()
) {
    val state = viewModel.state.collectAsState()
    val currState = state.value

    when (currState) {
        BooksViewModel.ScreenState.Initial -> {

        }

        is BooksViewModel.ScreenState.Loaded -> {
            val launcher = rememberLauncherForActivityResult(
                contract = GetContent()
            ) { uri ->
                uri?.let {
                    Log.d("BooksScreen", it.toString())
                    viewModel.processCommand(UploadPdfFile(uri))
                }
            }
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .padding(0.dp),
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Мои книги"
                            )
                        }
                    )
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                floatingActionButton = {
                    FloatingActionButton(
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.primary,
                        onClick = {
                            launcher.launch("application/pdf")
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add),
                            contentDescription = "Add book"
                        )
                    }
                },
                floatingActionButtonPosition = FabPosition.Center
            ) { paddingValues ->


                LazyColumn(
                    contentPadding = paddingValues
                ) {
                    items(currState.books, key = { it.id }) { book ->
                        CardBook(
                            bookWithCards = book,
                            onBookClicked = {
                                onBookClicked.invoke(book.id)
                            }
                        )
                    }

                }
            }
        }

        BooksViewModel.ScreenState.Loading -> {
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