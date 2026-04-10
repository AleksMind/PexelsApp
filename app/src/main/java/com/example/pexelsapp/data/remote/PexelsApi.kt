package com.example.pexelsapp.data.remote

import com.example.pexelsapp.data.remote.dto.CollectionsResponse
import com.example.pexelsapp.data.remote.dto.PhotoDto
import com.example.pexelsapp.data.remote.dto.PhotoResponse
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface PexelsApi {
    @Headers("Authorization: npkBmTxdJRYDFSVCDFLpPJzIfowIy01IR78aRjK0Xpx7AFh26ydjQT1l")
    @GET("curated")
    suspend fun getCuratedPhotos(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 30
    ): PhotoResponse

    @Headers("Authorization: npkBmTxdJRYDFSVCDFLpPJzIfowIy01IR78aRjK0Xpx7AFh26ydjQT1l")
    @GET("search")
    suspend fun searchPhotos(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 30
    ): PhotoResponse

    @Headers("Authorization: npkBmTxdJRYDFSVCDFLpPJzIfowIy01IR78aRjK0Xpx7AFh26ydjQT1l")
    @GET("collections/featured")
    suspend fun getFeaturedCollections(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 7
    ): CollectionsResponse

    @Headers("Authorization: npkBmTxdJRYDFSVCDFLpPJzIfowIy01IR78aRjK0Xpx7AFh26ydjQT1l")
    @GET("photos/{id}")
    suspend fun getPhotoDetails(@Path("id") id: Int): PhotoDto
}