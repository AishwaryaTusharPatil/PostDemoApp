package com.example.postdemoapp.presentation.posts

import com.example.postdemoapp.domain.model.Post

data class PostUiState(
    val posts: List<Post> = emptyList(),
    val favoritePosts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
