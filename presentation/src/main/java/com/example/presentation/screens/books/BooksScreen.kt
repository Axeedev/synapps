package com.example.presentation.screens.books

import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.presentation.R
import com.example.presentation.screens.books.BooksViewModel.BooksCommand.*
import com.example.presentation.screens.fragments.CardBook


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    modifier: Modifier = Modifier,
    onFabClicked: () -> Unit,
    onBookClicked: (String) -> Unit,
    viewModel: BooksViewModel = hiltViewModel()
) {
    val state = viewModel.state.collectAsState()
    val context = LocalContext.current
    when (val currState = state.value) {
        BooksViewModel.ScreenState.Initial -> {
        }
        is BooksViewModel.ScreenState.Loaded -> {
            val launcherGetContent = rememberLauncherForActivityResult(
                contract = GetContent()
            ) { uri ->
                uri?.let {
                    Log.d("BooksScreen", it.toString())
                    val fileName = getFileNameFromUri(context, it)
                    fileName?.let { s ->
                        Log.d("BooksScreen", s)
                    }
                    viewModel.processCommand(UploadPdfFile(uri))
                }
            }
            val launcherNotifications = rememberLauncherForActivityResult(
                contract = RequestPermission()
            ) {

            }
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .padding(0.dp),
                floatingActionButton = {
                    FloatingActionButton(
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.primary,
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launcherNotifications.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                            launcherGetContent.launch("application/pdf")
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add_round),
                            contentDescription = "Add book"
                        )
                    }
                },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                        title = {},
                        actions = {
                            if (currState.isBookProcessing){
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    )
                },
                floatingActionButtonPosition = FabPosition.Center
            ) { paddingValues ->
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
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

        is BooksViewModel.ScreenState.Error -> {}
    }
}


private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var name: String? = null
    context.contentResolver.getType(uri)?.let {
        Log.d("BooksScreen", it)
    }
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (it.moveToFirst() && nameIndex != -1) {
            name = it.getString(nameIndex)
        }
    }
    return name
}