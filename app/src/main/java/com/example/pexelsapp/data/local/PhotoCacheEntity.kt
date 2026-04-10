package com.example.pexelsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pexelsapp.domain.model.Photo
import com.example.pexelsapp.domain.model.PhotoSrc

@Entity(tableName = "photo_cache")
data class PhotoCacheEntity(
    @PrimaryKey
    val id: Int,
    val photographer: String,
    val originalUrl: String,
    val largeUrl: String,
    val mediumUrl: String,
    val smallUrl: String,
    val alt: String?,
    val timestamp: Long = System.currentTimeMillis()
)

fun PhotoCacheEntity.toPhoto() = Photo(
    id = id,
    photographer = photographer,
    src = PhotoSrc(
        original = originalUrl,
        large = largeUrl,
        medium = mediumUrl,
        small = smallUrl
    ),
    alt = alt
)

fun Photo.toPhotoCacheEntity() = PhotoCacheEntity(
    id = id,
    photographer = photographer,
    originalUrl = src.original,
    largeUrl = src.large,
    mediumUrl = src.medium,
    smallUrl = src.small,
    alt = alt,
    timestamp = System.currentTimeMillis()
)