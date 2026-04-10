package com.example.pexelsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pexelsapp.domain.model.Collection
import com.example.pexelsapp.domain.model.Photo
import com.example.pexelsapp.domain.model.PhotoSrc

@Entity(tableName = "collection_cache")
data class CollectionCacheEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val coverPhotoId: Int,
    val coverPhotographer: String,
    val coverOriginalUrl: String,
    val coverLargeUrl: String,
    val coverMediumUrl: String,
    val coverSmallUrl: String,
    val coverAlt: String?,
    val photosCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

fun CollectionCacheEntity.toCollection() = Collection(
    id = id,
    title = title,
    coverPhoto = Photo(
        id = coverPhotoId,
        photographer = coverPhotographer,
        src = PhotoSrc(
            original = coverOriginalUrl,
            large = coverLargeUrl,
            medium = coverMediumUrl,
            small = coverSmallUrl
        ),
        alt = coverAlt
    ),
    photosCount = photosCount
)

fun Collection.toCollectionCacheEntity() = CollectionCacheEntity(
    id = id,
    title = title,
    coverPhotoId = coverPhoto.id,
    coverPhotographer = coverPhoto.photographer,
    coverOriginalUrl = coverPhoto.src.original,
    coverLargeUrl = coverPhoto.src.large,
    coverMediumUrl = coverPhoto.src.medium,
    coverSmallUrl = coverPhoto.src.small,
    coverAlt = coverPhoto.alt,
    photosCount = photosCount
)