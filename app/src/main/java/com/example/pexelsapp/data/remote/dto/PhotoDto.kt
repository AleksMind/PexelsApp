package com.example.pexelsapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PhotoResponse(
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int,
    @SerializedName("photos")
    val photos: List<PhotoDto>,
    @SerializedName("total_results")
    val totalResults: Int
)

data class PhotoDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("photographer")
    val photographer: String,
    @SerializedName("src")
    val src: SrcDto,
    @SerializedName("alt")
    val alt: String?
)

data class SrcDto(
    @SerializedName("original")
    val original: String,
    @SerializedName("large")
    val large: String,
    @SerializedName("medium")
    val medium: String,
    @SerializedName("small")
    val small: String
)

fun PhotoDto.toPhoto() = com.example.pexelsapp.domain.model.Photo(
    id = id,
    photographer = photographer,
    src = com.example.pexelsapp.domain.model.PhotoSrc(
        original = src.original,
        large = src.large,
        medium = src.medium,
        small = src.small
    ),
    alt = alt
)