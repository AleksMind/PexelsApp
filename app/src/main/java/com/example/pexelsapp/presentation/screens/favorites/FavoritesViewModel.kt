package com.example.pexelsapp.presentation.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pexelsapp.data.repository.PhotoRepositoryImpl
import com.example.pexelsapp.domain.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: PhotoRepositoryImpl
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesState())
    val state = _state.asStateFlow()

    private var currentPage = 1
    private var isLoadingMore = false
    private var hasMorePages = true
    private val pageSize = 30
    private var allBookmarksCache = emptyList<Photo>()

    init {
        viewModelScope.launch {
            repository.getAllBookmarksFlow()
                .onStart {
                    _state.update { it.copy(isLoading = true) }
                }
                .catch { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }
                .collectLatest { bookmarks ->
                    allBookmarksCache = bookmarks
                    resetPagination()
                    loadPage()
                }
        }
    }

    private fun resetPagination() {
        currentPage = 1
        hasMorePages = true
        isLoadingMore = false
    }

    private fun loadPage() {
        val startIndex = (currentPage - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, allBookmarksCache.size)

        if (startIndex >= allBookmarksCache.size) {
            hasMorePages = false
            if (currentPage == 1) {
                _state.update {
                    it.copy(
                        photos = emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
            }
            return
        }

        val newPhotos = allBookmarksCache.subList(startIndex, endIndex)

        if (currentPage == 1) {
            _state.update {
                it.copy(
                    photos = newPhotos,
                    isLoading = false,
                    error = null
                )
            }
        } else {
            _state.update {
                it.copy(
                    photos = it.photos + newPhotos,
                    isLoading = false,
                    error = null
                )
            }
        }
    }

    fun loadMoreFavorites() {
        if (isLoadingMore || !hasMorePages) return

        viewModelScope.launch {
            isLoadingMore = true
            currentPage++
            loadPage()
            isLoadingMore = false
        }
    }

    fun removeBookmark(photo: Photo) {
        viewModelScope.launch {
            repository.removeBookmark(photo.id)
        }
    }

    data class FavoritesState(
        val photos: List<Photo> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )
}