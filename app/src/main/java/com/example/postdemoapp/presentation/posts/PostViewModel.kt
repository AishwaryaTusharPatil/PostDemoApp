package com.example.postdemoapp.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postdemoapp.domain.repository.PostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePosts()
        refreshPosts()
    }

    private fun observePosts() {
        viewModelScope.launch {
            repository.observePosts().collect { posts ->

                _uiState.update { currentState ->
                    currentState.copy(
                        posts = posts,
                        favoritePosts = posts.filter { it.isFavorite }
                    )
                }
            }
        }
    }

    fun refreshPosts() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                repository.refreshPosts()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }

            } catch (exception: IOException) {
                showNetworkError()

            } catch (exception: HttpException) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Server error: ${exception.code()}"
                    )
                }

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Unable to refresh posts."
                    )
                }
            }
        }
    }

    fun toggleFavorite(postId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(postId)
        }
    }

    fun removeFavorite(postId: Int) {
        viewModelScope.launch {
            repository.removeFavorite(postId)
        }
    }

    private fun showNetworkError() {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = if (it.posts.isEmpty()) {
                    "Network error. No cached posts available."
                } else {
                    "Unable to refresh. Showing saved posts."
                }
            )
        }
    }
}
