package com.example.pexelsapp.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pexelsapp.R
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.RectangleShape

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Favorites : Screen("favorites")
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onItemSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val homeSelectedIcon = painterResource(R.drawable.home)
    val homeUnselectedIcon = painterResource(R.drawable.home_unactive)
    val favoritesSelectedIcon = painterResource(R.drawable.favorites)
    val favoritesUnselectedIcon = painterResource(R.drawable.favorites_unactive)

    val items = listOf(
        Triple(Screen.Home, homeSelectedIcon, homeUnselectedIcon),
        Triple(Screen.Favorites, favoritesSelectedIcon, favoritesUnselectedIcon)
    )

    var selectedIndex by remember { mutableStateOf(0) }
    val itemPositions = remember { mutableStateListOf<Float>() }

    val itemWidth = 24.dp
    val indicatorWidth = 30.dp
    val density = LocalDensity.current

    val animatedOffset by animateDpAsState(
        targetValue = with(density) {
            if (itemPositions.isNotEmpty() && selectedIndex < itemPositions.size) {
                val itemCenterPx = itemPositions[selectedIndex] + itemWidth.toPx() / 2
                val indicatorCenterOffsetPx = indicatorWidth.toPx() / 2
                (itemCenterPx - indicatorCenterOffsetPx).toDp()
            } else {
                (itemWidth.toPx() / 2 - indicatorWidth.toPx() / 2).toDp()
            }
        },
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "indicator_offset"
    )

    LaunchedEffect(currentRoute) {
        selectedIndex = items.indexOfFirst { it.first.route == currentRoute }
            .takeIf { it != -1 } ?: 0
    }

    Surface(
        modifier = modifier
            .shadow(
                elevation = 32.dp,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.22f)
            ),
        color = Color.White
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                items.forEachIndexed { index, (screen, selectedIcon, unselectedIcon) ->
                    val isSelected = currentRoute == screen.route

                    NavigationBarItem(
                        icon = {
                            Box(
                                modifier = Modifier
                                    .onGloballyPositioned { layoutCoordinates ->
                                        val position = layoutCoordinates.positionInRoot().x
                                        if (itemPositions.size <= index) {
                                            itemPositions.add(position)
                                        } else if (itemPositions[index] != position) {
                                            itemPositions[index] = position
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = if (isSelected) selectedIcon else unselectedIcon,
                                    contentDescription = screen.route,
                                    modifier = Modifier.size(28.dp),
                                    tint = Color.Unspecified
                                )
                            }
                        },
                        label = null,
                        selected = isSelected,
                        onClick = { onItemSelected(screen) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Unspecified,
                            unselectedIconColor = Color.Unspecified,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = animatedOffset)
                    .width(indicatorWidth)
                    .height(3.dp)
                    .background(
                        color = Color(0xFFBC1C2C),
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}