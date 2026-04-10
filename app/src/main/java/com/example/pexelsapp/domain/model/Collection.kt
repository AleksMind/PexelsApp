package com.example.pexelsapp.domain.model

data class Collection(
    val id: String,
    val title: String,
    val coverPhoto: Photo,
    val photosCount: Int
)