package com.example.postdemoapp.presentation.posts

import com.example.postdemoapp.MainDispatcherRule
import com.example.postdemoapp.domain.model.Post
import com.example.postdemoapp.domain.repository.PostRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private val testDispatcher get() = mainDispatcherRule.testDispatcher
    private val postsFlow = MutableStateFlow<List<Post>>(emptyList())
    private lateinit var repository: PostRepository

    private val normalPost = Post(userId = 1, id = 1, title = "t1", body = "b1")
    private val favoritePost = Post(userId = 1, id = 2, title = "t2", body = "b2", isFavorite = true)

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        every { repository.observePosts() } returns postsFlow
        coEvery { repository.refreshPosts() } returns Unit
    }


    private fun createViewModel() = PostsViewModel(repository)

    @Test
    fun `initial state before coroutines run should be loading-free and empty`() {
        val state = createViewModel().uiState.value

        assertTrue(state.posts.isEmpty())
        assertTrue(state.favoritePosts.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `init should refresh posts and finish without error`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.refreshPosts() }
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `refresh should set loading while repository call is pending`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        coEvery { repository.refreshPosts() } coAnswers { gate.await() }

        val viewModel = createViewModel()
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `observed posts should populate posts and favoritePosts`() = runTest(testDispatcher) {
        postsFlow.value = listOf(normalPost, favoritePost)
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(normalPost, favoritePost), state.posts)
        assertEquals(listOf(favoritePost), state.favoritePosts)
    }

    @Test
    fun `new emission from repository should update state`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.posts.isEmpty())

        postsFlow.value = listOf(normalPost)
        advanceUntilIdle()
        assertEquals(listOf(normalPost), viewModel.uiState.value.posts)
        assertTrue(viewModel.uiState.value.favoritePosts.isEmpty())

        postsFlow.value = listOf(normalPost.copy(isFavorite = true))
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.favoritePosts.size)
    }

    @Test
    fun `IOException with no cached posts should show no cache message`() = runTest(testDispatcher) {
        coEvery { repository.refreshPosts() } throws IOException("offline")

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Network error. No cached posts available.", state.errorMessage)
    }

    @Test
    fun `IOException with cached posts should show saved posts message`() = runTest(testDispatcher) {
        postsFlow.value = listOf(normalPost)
        coEvery { repository.refreshPosts() } throws IOException("offline")

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Unable to refresh. Showing saved posts.", state.errorMessage)
        assertEquals(listOf(normalPost), state.posts)
    }

    @Test
    fun `HttpException should show server error with code`() = runTest(testDispatcher) {
        val exception = mockk<HttpException>()
        every { exception.code() } returns 503
        coEvery { repository.refreshPosts() } throws exception

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Server error: 503", state.errorMessage)
    }

    @Test
    fun `unexpected exception should show generic error`() = runTest(testDispatcher) {
        coEvery { repository.refreshPosts() } throws IllegalStateException("boom")

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Unable to refresh posts.", state.errorMessage)
    }

    @Test
    fun `retry after error should clear error on success`() = runTest(testDispatcher) {
        coEvery { repository.refreshPosts() } throws IOException("offline")
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)

        coEvery { repository.refreshPosts() } returns Unit
        viewModel.refreshPosts()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
        coVerify(exactly = 2) { repository.refreshPosts() }
    }

    @Test
    fun `refresh should clear previous error while loading`() = runTest(testDispatcher) {
        coEvery { repository.refreshPosts() } throws IOException("offline")
        val viewModel = createViewModel()
        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        coEvery { repository.refreshPosts() } coAnswers { gate.await() }
        viewModel.refreshPosts()
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)

        gate.complete(Unit)
        advanceUntilIdle()
    }

    @Test
    fun `toggleFavorite should delegate to repository`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.toggleFavorite(7)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.toggleFavorite(7) }
    }

    @Test
    fun `removeFavorite should delegate to repository`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.removeFavorite(9)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.removeFavorite(9) }
    }
}
