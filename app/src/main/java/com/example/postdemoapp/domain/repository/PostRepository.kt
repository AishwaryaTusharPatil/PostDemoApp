package com.example.postdemoapp.domain.repository

import com.example.postdemoapp.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {

    fun observePosts(): Flow<List<Post>>

    fun observeFavoritePosts(): Flow<List<Post>>

    suspend fun refreshPosts()

    suspend fun toggleFavorite(postId: Int)

    suspend fun removeFavorite(postId: Int)
}