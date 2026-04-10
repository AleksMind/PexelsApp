package com.example.pexelsapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Photo(
    val id: Int,
    val photographer: String,
    val src: PhotoSrc,
    val alt: String? = null,
    val url: String? = null,
    val avgColor: String? = null
) : Parcelable

@Parcelize
data class PhotoSrc(
    val original: String,
    val large: String,
    val medium: String,
    val small: String
) : Parcelable