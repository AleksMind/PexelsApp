package com.example.pexelsapp.presentation.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.pexelsapp.presentation.SearchViewModel
import com.example.pexelsapp.presentation.components.*
import com.example.pexelsapp.domain.model.Photo
import android.widget.Toast

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val curatedState by viewModel.curatedState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val collectionsState by viewModel.collectionsState.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    var selectedCollectionId by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyStaggeredGridState()
    val context = LocalContext.current

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            SearchBar(
                query = searchState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                onClear = viewModel::clearSearch,
                onSearchAction = viewModel::onSearchAction,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (collectionsState.collections.isEmpty() && curatedState.isLoading) {
                HorizontalProgressBar(modifier = Modifier.padding(top = 4.dp))
            }

            if (searchState.searchQuery.isEmpty()) {
                FeaturedCollections(
                    collections = collectionsState.collections,
                    isLoading = collectionsState.isLoading,
                    selectedCollectionId = selectedCollectionId,
                    modifier = Modifier.padding(top = 8.dp),
                    onCollectionClick = { collection ->
                        selectedCollectionId = collection.id
                        viewModel.loadPhotosByCollection(collection.title)
                    }
                )
            }

            if (collectionsState.collections.isNotEmpty() && curatedState.isLoading) {
                HorizontalProgressBar(modifier = Modifier.padding(top = 4.dp))
            }

            when {
                searchState.searchQuery.isNotEmpty() -> {
                    val showSearchShimmer = searchState.isSearching ||
                            (searchState.searchResults.isEmpty() && searchState.searchError == null)

                    if (showSearchShimmer) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ShimmerPhotoGrid()
                        }
                    } else if (searchState.searchError != null && searchState.searchResults.isEmpty()) {
                        NetworkStub(
                            message = searchState.searchError ?: "Something went wrong",
                            onTryAgain = {
                                viewModel.retryLoading()
                            }
                        )
                    } else if (searchState.searchResults.isEmpty()) {
                        EmptyState(
                            message = "No results found",
                            onExploreClick = {
                                viewModel.clearSearch()
                                viewModel.retryLoading()
                            }
                        )
                    } else {
                        PhotoGrid(
                            photos = searchState.searchResults,
                            isLoading = searchState.isSearching && searchState.searchResults.isEmpty(),
                            onPhotoClick = { photo ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("photo", photo)
                                navController.navigate("detail/${photo.id}?source=home")
                            },
                            onLoadMore = { viewModel.loadMoreSearchResults() },
                            modifier = Modifier.padding(top = 18.dp),
                            listState = listState
                        )
                    }
                }
                else -> {
                    val showCuratedShimmer = curatedState.isLoading && curatedState.photos.isEmpty()

                    if (showCuratedShimmer) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ShimmerPhotoGrid()
                        }
                    } else if (curatedState.isNetworkError && curatedState.photos.isEmpty()) {
                        NetworkStub(
                            message = curatedState.error ?: "Network error",
                            onTryAgain = { viewModel.retryLoading() }
                        )
                    } else if (curatedState.error != null && curatedState.photos.isEmpty()) {
                        EmptyState(
                            message = curatedState.error ?: "Something went wrong",
                            onExploreClick = {
                                viewModel.clearSearch()
                                viewModel.retryLoading()
                            }
                        )
                    } else {
                        PhotoGrid(
                            photos = curatedState.photos,
                            isLoading = curatedState.isLoading,
                            onPhotoClick = { photo ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("photo", photo)
                                navController.navigate("detail/${photo.id}?source=home")
                            },
                            onLoadMore = { viewModel.loadMoreCuratedPhotos() },
                            modifier = Modifier.padding(top = 18.dp),
                            listState = listState
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.04f)
                        ),
                        startY = 0.92f,
                        endY = 1f
                    )
                )
        )
    }
}