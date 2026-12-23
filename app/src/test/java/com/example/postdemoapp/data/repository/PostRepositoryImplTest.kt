
package com.example.postdemoapp.data.repository

import com.example.postdemoapp.data.local.dao.PostDao
import com.example.postdemoapp.data.local.entity.PostEntity
import com.example.postdemoapp.data.remote.api.PostApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PostRepositoryImplTest {

    private lateinit var api: PostApiService
    private lateinit var postDao: PostDao
    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        postDao = mockk()
        repository = PostRepositoryImpl(api, postDao)
    }

    @Test
    fun `observePosts returns mapped domain posts`() = runTest {

        // Arrange
        val entities = listOf(
            PostEntity(
                userId = 1,
                id = 101,
                title = "Test title",
                body = "Test body",
                isFavorite = false
            )
        )

        every { postDao.observePosts() } returns flowOf(entities)

        // Act
        val result = repository.observePosts().first()

        // Assert
        assertEquals(1, result.size)
        assertEquals(1, result[0].userId)
        assertEquals(101, result[0].id)
        assertEquals("Test title", result[0].title)
        assertEquals("Test body", result[0].body)
        assertEquals(false, result[0].isFavorite)
    }

    @Test
    fun `observeFavoritePosts returns mapped favorite posts`() = runTest {

        // Arrange
        val entities = listOf(
            PostEntity(
                userId = 1,
                id = 101,
                title = "Favorite post",
                body = "Favorite body",
                isFavorite = true
            )
        )

        every { postDao.observeFavoritePosts() } returns flowOf(entities)

        // Act
        val result = repository.observeFavoritePosts().first()

        // Assert
        assertEquals(1, result.size)
        assertEquals(true, result[0].isFavorite)
        assertEquals("Favorite post", result[0].title)
    }

    @Test
    fun `refreshPosts fetches remote posts and saves them locally`() = runTest {
        // Arrange
        val remotePosts = emptyList<com.example.postdemoapp.data.remote.dto.PostDto>()

        coEvery { api.getPosts() } returns remotePosts
        coEvery { postDao.refreshPosts(any()) } returns Unit

        // Act
        repository.refreshPosts()

        // Assert
        coVerify(exactly = 1) { api.getPosts() }
        coVerify(exactly = 1) { postDao.refreshPosts(emptyList()) }
    }

    @Test
    fun `refreshPosts propagates API exception`() = runTest {
        // Arrange
        coEvery { api.getPosts() } throws RuntimeException("Network error")

        // Act + Assert
        try {
            repository.refreshPosts()
            throw AssertionError("Expected exception was not thrown")
        } catch (exception: RuntimeException) {
            assertEquals("Network error", exception.message)
        }
    }

    @Test
    fun `toggleFavorite delegates to DAO`() = runTest {
        // Arrange
        coEvery { postDao.toggleFavorite(1) } returns Unit

        // Act
        repository.toggleFavorite(1)

        // Assert
        coVerify(exactly = 1) { postDao.toggleFavorite(1) }
    }

    @Test
    fun `removeFavorite delegates to DAO`() = runTest {
        // Arrange
        coEvery { postDao.removeFavorite(1) } returns Unit

        // Act
        repository.removeFavorite(1)

        // Assert
        coVerify(exactly = 1) { postDao.removeFavorite(1) }
    }
}
