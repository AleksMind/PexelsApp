package com.example.pexelsapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pexelsapp.domain.model.Collection

val SelectedFilterColor = Color(0xFFBC1C2C)
val UnselectedFilterColor = Color(0xFFF3F5F9)
val UnselectedTextColor = Color(0xFF201C1C)

@Composable
fun FeaturedCollections(
    collections: List<Collection>,
    isLoading: Boolean,
    selectedCollectionId: String? = null,
    modifier: Modifier = Modifier,
    onCollectionClick: (Collection) -> Unit = {}
) {
    val sortedCollections = remember(collections, selectedCollectionId) {
        if (selectedCollectionId != null) {
            val active = collections.find { it.id == selectedCollectionId }
            val others = collections.filter { it.id != selectedCollectionId }
            listOfNotNull(active) + others
        } else {
            collections
        }
    }
    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
    ) {
        if (isLoading && collections.isEmpty()) {
            LazyRow(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(7) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = UnselectedFilterColor,
                        modifier = Modifier
                    ) {
                        Text(
                            text = "Loading...",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        } else if (collections.isNotEmpty()) {
            LazyRow(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                items(sortedCollections) { collection ->
                    val isSelected = selectedCollectionId == collection.id
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = if (isSelected) SelectedFilterColor else UnselectedFilterColor,
                        modifier = Modifier.clickable { onCollectionClick(collection) }
                    ) {
                        Text(
                            text = collection.title,
                            color = if (isSelected) Color.White else UnselectedTextColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}