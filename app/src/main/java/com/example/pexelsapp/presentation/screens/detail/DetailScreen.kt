package com.example.pexelsapp.presentation.screens.detail

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pexelsapp.R
import com.example.pexelsapp.presentation.components.HorizontalProgressBar
import kotlin.math.roundToInt
import android.widget.Toast
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    photoId: Int,
    navController: NavController,
    source: String = "home",
    viewModel: DetailViewModel = hiltViewModel()
) {
    val photoDetails by viewModel.photoDetails.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val downloadState by viewModel.downloadState.collectAsState()
    val photoLoadError by viewModel.photoLoadError.collectAsState()
    val context = LocalContext.current
    val density = LocalDensity.current

    var isInitialized by remember { mutableStateOf(false) }
    var previousBookmarkedState by remember { mutableStateOf(false) }

    LaunchedEffect(photoId) {
        if (source == "home") {
            viewModel.loadPhotoDetails(photoId)
        } else {
            viewModel.loadPhotoFromBookmark(photoId)
        }
        viewModel.checkBookmarkStatus(photoId)
    }

    LaunchedEffect(photoLoadError) {
        photoLoadError?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    val photo = photoDetails

    var offsetX by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var shouldReturn by remember { mutableStateOf(false) }
    val maxOffset = with(density) { 144.dp.toPx() }
    val isSwipedEnough = offsetX >= maxOffset

    var scale by remember { mutableStateOf(1f) }
    var translation by remember { mutableStateOf(Offset.Zero) }
    var isInteracting by remember { mutableStateOf(false) }
    var isZooming by remember { mutableStateOf(false) }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scale"
    )

    val animatedTranslationX by animateFloatAsState(
        targetValue = translation.x,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "translation_x"
    )

    val animatedTranslationY by animateFloatAsState(
        targetValue = translation.y,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "translation_y"
    )

    LaunchedEffect(isInteracting) {
        if (!isInteracting && (scale != 1f || translation != Offset.Zero)) {
            delay(300)
            scale = 1f
            translation = Offset.Zero
        }
    }

    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "offset_animation"
    )

    LaunchedEffect(downloadState) {
        when (downloadState) {
            is DetailViewModel.DownloadState.Success -> {
                Toast.makeText(context, "Image downloaded successfully!", Toast.LENGTH_SHORT).show()
                viewModel.resetDownloadState()
                shouldReturn = true
            }
            is DetailViewModel.DownloadState.Error -> {
                val error = (downloadState as DetailViewModel.DownloadState.Error).message
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                viewModel.resetDownloadState()
                shouldReturn = true
            }
            else -> {}
        }
    }

    LaunchedEffect(shouldReturn) {
        if (shouldReturn) {
            delay(1000)
            offsetX = 0f
            shouldReturn = false
        }
    }

    LaunchedEffect(isBookmarked) {
        if (!isInitialized && !isLoading) {
            previousBookmarkedState = isBookmarked
            isInitialized = true
        } else if (isInitialized && previousBookmarkedState != isBookmarked) {
            if (isBookmarked) {
                Toast.makeText(context, "Added to favorites", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
            }
            previousBookmarkedState = isBookmarked
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = "Back",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                text = photo?.photographer ?: "Loading...",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF201C1C),
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (isLoading) {
            HorizontalProgressBar(modifier = Modifier.padding(horizontal = 16.dp))
        }

        if (photo != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                AsyncImage(
                    model = photo.src.large,
                    contentDescription = photo.alt ?: "Photo by ${photo.photographer}",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .graphicsLayer(
                            scaleX = animatedScale,
                            scaleY = animatedScale,
                            translationX = animatedTranslationX,
                            translationY = animatedTranslationY
                        )
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (isInteracting && event.changes.all { !it.pressed }) {
                                        isInteracting = false
                                    }
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                isInteracting = true
                                scale = (scale * zoom).coerceIn(0.5f, 3f)
                                if (scale > 1f) {
                                    translation += pan
                                } else {
                                    scale = 1f
                                    translation = Offset.Zero
                                }
                            }
                        },
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFFF3F5F9))
                ) {
                    val stripeWidth = with(density) { (animatedOffset + 65f).toDp() }

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(stripeWidth)
                            .background(Color(0xFFBC1C2C))
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(
                                CustomClipShape(
                                    left = with(density) { stripeWidth.toPx() },
                                    top = 0f,
                                    right = with(density) { 200.dp.toPx() },
                                    bottom = with(density) { 56.dp.toPx() }
                                )
                            )
                    ) {
                        Text(
                            text = "Download",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF201C1C),
                            modifier = Modifier
                                .padding(start = 28.dp)
                                .align(Alignment.Center)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                            .fillMaxHeight()
                            .width(56.dp)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = {
                                        isDragging = false
                                        if (offsetX >= maxOffset) {
                                            val url = photo?.src?.large ?: photo?.src?.original ?: ""
                                            viewModel.downloadImage(context, url)
                                        } else {
                                            offsetX = 0f
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        offsetX = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val newOffset = offsetX + dragAmount.x
                                        offsetX = newOffset.coerceIn(0f, maxOffset)
                                    }
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.download),
                                contentDescription = "Download",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = {
                        viewModel.toggleBookmark(photo)
                    },
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isBookmarked) R.drawable.bookmark_active else R.drawable.bookmark
                        ),
                        contentDescription = if (isBookmarked) "Remove from favorites" else "Add to favorites",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        } else if (photoLoadError != null && !isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Image not found",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF201C1C)
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFBC1C2C)
                    )
                ) {
                    Text(
                        text = "Explore",
                        color = Color(0xFFBC1C2C),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

class CustomClipShape(
    private val left: Float,
    private val top: Float,
    private val right: Float,
    private val bottom: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        return Outline.Rectangle(
            Rect(
                left = left.coerceIn(0f, size.width),
                top = top.coerceIn(0f, size.height),
                right = right.coerceIn(0f, size.width),
                bottom = bottom.coerceIn(0f, size.height)
            )
        )
    }
}