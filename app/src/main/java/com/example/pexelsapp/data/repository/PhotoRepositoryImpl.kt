package com.example.pexelsapp.data.repository

import com.example.pexelsapp.data.local.AppDatabase
import com.example.pexelsapp.data.local.toBookmarkEntity
import com.example.pexelsapp.data.local.toCollection
import com.example.pexelsapp.data.local.toCollectionCacheEntity
import com.example.pexelsapp.data.local.toPhoto
import com.example.pexelsapp.data.local.toPhotoCacheEntity
import com.example.pexelsapp.data.remote.PexelsApi
import com.example.pexelsapp.data.remote.dto.toCollection
import com.example.pexelsapp.data.remote.dto.toPhoto
import com.example.pexelsapp.domain.model.Collection
import com.example.pexelsapp.domain.model.Photo
import com.example.pexelsapp.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.emptyList

@Singleton
class PhotoRepositoryImpl @Inject constructor(
    private val api: PexelsApi,
    private val database: AppDatabase
) {

    private val CACHE_EXPIRY_HOURS = 1L
    private val CACHE_EXPIRY_MS = CACHE_EXPIRY_HOURS * 60 * 60 * 1000

    private fun isCacheValid(timestamp: Long): Boolean {
        val currentTime = System.currentTimeMillis()
        return (currentTime - timestamp) < CACHE_EXPIRY_MS
    }

    suspend fun getCuratedPhotos(page: Int = 1): Resource<List<Photo>> {
        return try {
            val response = api.getCuratedPhotos(page = page, perPage = 30)
            if (response.photos.isNotEmpty()) {
                val photos = response.photos.map { it.toPhoto() }
                database.photoCacheDao().insertAll(photos.map { it.toPhotoCacheEntity() })
                Resource.Success(photos)
            } else {
                Resource.Error("No photos found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun searchPhotos(query: String, page: Int = 1): Resource<List<Photo>> {
        return try {
            val response = api.searchPhotos(query = query, page = page, perPage = 30)
            if (response.photos.isNotEmpty()) {
                Resource.Success(response.photos.map { it.toPhoto() })
            } else {
                Resource.Success(emptyList())
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Search failed")
        }
    }

    suspend fun getFeaturedCollections(page: Int = 1, perPage: Int = 7): Resource<List<Collection>> {
        return try {
            val response = api.getFeaturedCollections(page = page, perPage = perPage)
            if (response.collections.isNotEmpty()) {
                val collections = response.collections.map { it.toCollection() }
                database.collectionCacheDao().insertAll(collections.map { it.toCollectionCacheEntity() })
                Resource.Success(collections)
            } else {
                Resource.Error("No collections found")
            }
        } catch (e: Exception) {
            val cachedCollections = getCachedFeaturedCollections()
            if (cachedCollections.isNotEmpty()) {
                Resource.Success(cachedCollections)
            } else {
                Resource.Error(e.message ?: "Failed to load collections")
            }
        }
    }

    suspend fun getPhotoDetails(photoId: Int): Resource<Photo> {
        return try {
            val response = api.getPhotoDetails(photoId)
            Resource.Success(response.toPhoto())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load photo details")
        }
    }

    suspend fun addBookmark(photo: Photo) {
        database.bookmarkDao().insert(photo.toBookmarkEntity())
    }

    suspend fun removeBookmark(photoId: Int) {
        database.bookmarkDao().delete(photoId)
    }

    suspend fun isBookmarked(photoId: Int): Boolean {
        return database.bookmarkDao().isBookmarked(photoId) > 0
    }

    fun getAllBookmarksFlow(): Flow<List<Photo>> {
        return database.bookmarkDao().getAllBookmarksFlow().map { entities ->
            entities.map { it.toPhoto() }
        }
    }

    suspend fun getAllBookmarks(): List<Photo> {
        return database.bookmarkDao().getAllBookmarksFlow().first().map { it.toPhoto() }
    }

    suspend fun getBookmarkById(photoId: Int): Photo? {
        return database.bookmarkDao().getBookmark(photoId)?.toPhoto()
    }

    suspend fun getCachedCuratedPhotos(): List<Photo> {
        return try {
            val cachedPhotos = database.photoCacheDao().getAllPhotos()
            cachedPhotos.filter { isCacheValid(it.timestamp) }.map { it.toPhoto() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCachedFeaturedCollections(): List<Collection> {
        return try {
            val cachedCollections = database.collectionCacheDao().getAllCollections()
            cachedCollections.filter { isCacheValid(it.timestamp) }.map { it.toCollection() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}