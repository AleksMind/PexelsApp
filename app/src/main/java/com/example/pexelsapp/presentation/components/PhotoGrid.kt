package com.example.pexelsapp.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pexelsapp.R
import com.example.pexelsapp.domain.model.Photo

@Composable
fun PhotoGrid(
    photos: List<Photo>,
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    onPhotoClick: (Photo) -> Unit = {},
    onLoadMore: () -> Unit = {},
    isLoading: Boolean = false
) {
    LaunchedEffect(listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index) {
        val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@LaunchedEffect
        val totalItems = photos.size
        if (lastVisibleIndex >= totalItems - 3 && totalItems > 0) {
            onLoadMore()
        }
    }
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(0.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalItemSpacing = 8.dp
    ) {
        if (isLoading && photos.isEmpty()) {
            items(6) {
                ShimmerPhotoItem(modifier = Modifier.fillMaxWidth())
            }
        } else {
            items(
                items = photos,
                key = { photo -> photo.id }
            ) { photo ->
                PhotoItem(
                    photo = photo,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onPhotoClick(photo) }
                )
            }
        }
    }
}

@Composable
fun PhotoItem(
    photo: Photo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val heightMultiplier = when (photo.id % 4) {
        0 -> 1.2f
        1 -> 0.9f
        2 -> 1.1f
        else -> 1.0f
    }
    val baseHeight = 200
    val imageHeight = (baseHeight * heightMultiplier).dp

    var isLoading by remember { mutableStateOf(true) }
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.5f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "scale"
    )

    Box(
        modifier = modifier
            .height(imageHeight)
            .clip(RoundedCornerShape(16.dp))
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var isDragging = false
                    isPressed = true
                    try {
                        do {
                            val event = awaitPointerEvent()
                            if (event.changes.any { it.positionChange() != androidx.compose.ui.geometry.Offset.Zero }) {
                                isDragging = true
                                isPressed = false
                                break
                            }
                        } while (event.changes.any { it.pressed })
                    } finally {
                        if (!isDragging) {
                            isPressed = false
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = photo.src.medium,
            contentDescription = photo.alt ?: "Photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false }
        )

        if (isLoading) {
            Icon(
                painter = painterResource(R.drawable.ic_placeholder),
                contentDescription = "Loading",
                modifier = Modifier.size(48.dp)
            )
        }
    }
}