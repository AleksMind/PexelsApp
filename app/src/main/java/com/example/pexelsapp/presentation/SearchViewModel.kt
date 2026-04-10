package com.example.pexelsapp.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pexelsapp.data.repository.PhotoRepositoryImpl
import com.example.pexelsapp.domain.model.Collection
import com.example.pexelsapp.domain.model.Photo
import com.example.pexelsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: PhotoRepositoryImpl
) : ViewModel() {

    private val _searchState = MutableStateFlow(SearchState())
    val searchState = _searchState.asStateFlow()

    private val _curatedState = MutableStateFlow(CuratedState())
    val curatedState = _curatedState.asStateFlow()

    private val _collectionsState = MutableStateFlow(CollectionsState())
    val collectionsState = _collectionsState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private var searchJob: kotlinx.coroutines.Job? = null
    private val searchDebounceTime = 500L

    private var currentCuratedPage = 1
    private var isLoadingMoreCurated = false
    private var hasMoreCuratedPages = true

    private var currentSearchPage = 1
    private var isLoadingMoreSearch = false
    private var hasMoreSearchPages = true
    private var lastSearchQuery = ""

    init {
        loadCuratedPhotos()
        loadFeaturedCollections()
    }

    fun onSearchQueryChange(query: String) {
        _searchState.update { it.copy(searchQuery = query) }

        searchJob?.cancel()
        if (query.isNotEmpty()) {
            searchJob = viewModelScope.launch {
                kotlinx.coroutines.delay(searchDebounceTime)
                performSearch(query)
            }
        } else {
            loadCuratedPhotos()
        }
    }

    fun onSearchAction() {
        val query = _searchState.value.searchQuery
        if (query.isNotEmpty()) {
            searchJob?.cancel()
            performSearch(query)
        }
    }

    fun clearSearch() {
        _searchState.update { it.copy(searchQuery = "") }
        loadCuratedPhotos()
    }

    fun retryLoading() {
        if (_searchState.value.searchQuery.isEmpty()) {
            loadCuratedPhotos()
            loadFeaturedCollections()
        } else {
            performSearch(_searchState.value.searchQuery)
        }
    }

    fun clearToast() {
        _toastMessage.update { null }
    }

    private fun showToast(message: String) {
        _toastMessage.update { message }
    }

    private fun isNetworkError(error: String?): Boolean {
        return error?.contains("Unable to resolve host") == true ||
                error?.contains("failed to connect") == true ||
                error?.contains("timeout") == true ||
                error?.contains("Network") == true
    }

    private fun loadCuratedPhotos() {
        viewModelScope.launch {
            val cachedPhotos = repository.getCachedCuratedPhotos()
            val hasValidCache = cachedPhotos.isNotEmpty()

            if (hasValidCache) {
                _curatedState.update {
                    it.copy(
                        photos = cachedPhotos,
                        isLoading = true,
                        isNetworkError = false,
                        error = null
                    )
                }
            }

            when (val result = repository.getCuratedPhotos()) {
                is Resource.Success -> {
                    _curatedState.update {
                        it.copy(
                            photos = result.data ?: emptyList(),
                            isLoading = false,
                            error = null,
                            isNetworkError = false
                        )
                    }
                }
                is Resource.Error -> {
                    val isNoInternet = isNetworkError(result.message)

                    if (!hasValidCache && isNoInternet) {
                        _curatedState.update {
                            it.copy(
                                photos = emptyList(),
                                isLoading = false,
                                error = "No internet connection",
                                isNetworkError = true
                            )
                        }
                    } else if (!hasValidCache) {
                        showToast(getReadableErrorMessage(result.message))
                        _curatedState.update {
                            it.copy(
                                photos = emptyList(),
                                isLoading = false,
                                error = result.message,
                                isNetworkError = true
                            )
                        }
                    } else {
                        showToast("No internet connection. Showing cached data.")
                        _curatedState.update {
                            it.copy(
                                isLoading = false,
                                isNetworkError = true,
                                error = result.message
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    private fun loadFeaturedCollections() {
        viewModelScope.launch {
            _collectionsState.update { it.copy(isLoading = true) }
            when (val result = repository.getFeaturedCollections()) {
                is Resource.Success -> {
                    _collectionsState.update {
                        it.copy(
                            collections = result.data ?: emptyList(),
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Resource.Error -> {
                    val hasCollections = _collectionsState.value.collections.isNotEmpty()
                    if (hasCollections) {
                        _collectionsState.update {
                            it.copy(
                                isLoading = false,
                                error = null
                            )
                        }
                    } else {
                        _collectionsState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    fun loadMoreCuratedPhotos() {
        if (isLoadingMoreCurated || !hasMoreCuratedPages) return

        viewModelScope.launch {
            isLoadingMoreCurated = true
            currentCuratedPage++

            when (val result = repository.getCuratedPhotos(page = currentCuratedPage)) {
                is Resource.Success -> {
                    val newPhotos = result.data ?: emptyList()
                    if (newPhotos.isEmpty()) {
                        hasMoreCuratedPages = false
                    } else {
                        _curatedState.update {
                            it.copy(photos = it.photos + newPhotos)
                        }
                    }
                    isLoadingMoreCurated = false
                }
                is Resource.Error -> {
                    isLoadingMoreCurated = false
                    hasMoreCuratedPages = false
                }
                else -> {}
            }
        }
    }

    fun loadMoreSearchResults() {
        if (isLoadingMoreSearch || !hasMoreSearchPages) return
        val query = _searchState.value.searchQuery
        if (query.isEmpty()) return

        viewModelScope.launch {
            isLoadingMoreSearch = true
            currentSearchPage++

            when (val result = repository.searchPhotos(query = query, page = currentSearchPage)) {
                is Resource.Success -> {
                    val newPhotos = result.data ?: emptyList()
                    if (newPhotos.isEmpty()) {
                        hasMoreSearchPages = false
                    } else {
                        _searchState.update {
                            it.copy(searchResults = it.searchResults + newPhotos)
                        }
                    }
                    isLoadingMoreSearch = false
                }
                is Resource.Error -> {
                    isLoadingMoreSearch = false
                    hasMoreSearchPages = false
                }
                else -> {}
            }
        }
    }

    private fun performSearch(query: String) {
        currentSearchPage = 1
        isLoadingMoreSearch = false
        hasMoreSearchPages = true
        lastSearchQuery = query

        viewModelScope.launch {
            val hasCachedData = _searchState.value.searchResults.isNotEmpty()

            _searchState.update {
                it.copy(
                    isSearching = true,
                    isNetworkError = false,
                    searchError = null
                )
            }

            when (val result = repository.searchPhotos(query)) {
                is Resource.Success -> {
                    _searchState.update {
                        it.copy(
                            searchResults = result.data ?: emptyList(),
                            isSearching = false,
                            searchError = null,
                            isNetworkError = false
                        )
                    }
                }
                is Resource.Error -> {
                    val isNoInternet = isNetworkError(result.message)

                    if (isNoInternet && hasCachedData) {
                        showToast("No internet connection. Showing cached data.")
                        _searchState.update {
                            it.copy(
                                isSearching = false,
                                isNetworkError = true,
                                searchError = result.message
                            )
                        }
                    } else if (isNoInternet && !hasCachedData) {
                        _searchState.update {
                            it.copy(
                                searchResults = emptyList(),
                                isSearching = false,
                                searchError = result.message ?: "No internet connection",
                                isNetworkError = true
                            )
                        }
                    } else {
                        showToast(getReadableErrorMessage(result.message))
                        _searchState.update {
                            it.copy(
                                searchResults = emptyList(),
                                isSearching = false,
                                searchError = result.message,
                                isNetworkError = true
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    private fun getReadableErrorMessage(error: String?): String {
        return when {
            error == null -> "Something went wrong"
            error.contains("Unable to resolve host") -> "No internet connection"
            error.contains("timeout") -> "Connection timeout. Please try again."
            error.contains("500") -> "Server error. Please try later."
            error.contains("404") -> "Service unavailable. Please try later."
            else -> "Something went wrong. Please try again."
        }
    }

    fun loadPhotosByCollection(query: String) {
        _searchState.update { it.copy(searchQuery = query) }
        performSearch(query)
    }

    data class SearchState(
        val searchQuery: String = "",
        val searchResults: List<Photo> = emptyList(),
        val isSearching: Boolean = false,
        val searchError: String? = null,
        val isNetworkError: Boolean = false
    )

    data class CuratedState(
        val photos: List<Photo> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isNetworkError: Boolean = false
    )

    data class CollectionsState(
        val collections: List<Collection> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )
}