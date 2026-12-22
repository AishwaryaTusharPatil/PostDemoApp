package com.example.postdemoapp.presentation.posts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    postsViewModel: PostsViewModel = hiltViewModel()
) {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    val tabs = listOf("Posts", "Favorites")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("PostApp")
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        text = {
                            Text(title)
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> PostsTab(postsViewModel)
                1 -> FavoritesTab(postsViewModel)
            }
        }
    }
}