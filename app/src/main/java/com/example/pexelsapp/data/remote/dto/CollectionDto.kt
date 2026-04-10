package com.example.pexelsapp.data.remote.dto

import com.example.pexelsapp.domain.model.Collection
import com.google.gson.annotations.SerializedName

data class CollectionsResponse(
    @SerializedName("collections")
    val collections: List<CollectionDto>,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = null,
    @SerializedName("total_results")
    val totalResults: Int? = null
)

data class CollectionDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("cover_photo")
    val coverPhoto: PhotoDto? = null,
    @SerializedName("photos_count")
    val photosCount: Int = 0
)

fun CollectionDto.toCollection() = Collection(
    id = id,
    title = title,
    coverPhoto = coverPhoto?.toPhoto() ?: PhotoDto(
        id = 0,
        photographer = "Unknown",
        src = SrcDto("", "", "", ""),
        alt = null
    ).toPhoto(),
    photosCount = photosCount
)