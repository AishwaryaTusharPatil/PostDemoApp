package com.example.postdemoapp.data.repository

import com.example.postdemoapp.domain.model.Post
import com.example.postdemoapp.data.remote.api.PostApiService
import com.example.postdemoapp.domain.repository.PostRepository

import com.example.postdemoapp.data.local.dao.PostDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val api: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    override fun observePosts(): Flow<List<Post>> {
        return postDao.observePosts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeFavoritePosts(): Flow<List<Post>> {
        return postDao.observeFavoritePosts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshPosts() {
        val remotePosts = api.getPosts()

        postDao.refreshPosts(
            remotePosts.map { it.toEntity() }
        )
    }

    override suspend fun toggleFavorite(postId: Int) {
        postDao.toggleFavorite(postId)
    }

    override suspend fun removeFavorite(postId: Int) {
        postDao.removeFavorite(postId)
    }
}