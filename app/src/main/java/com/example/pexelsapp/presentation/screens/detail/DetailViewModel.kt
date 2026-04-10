package com.example.pexelsapp.presentation.screens.detail

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pexelsapp.data.repository.PhotoRepositoryImpl
import com.example.pexelsapp.domain.model.Photo
import com.example.pexelsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: PhotoRepositoryImpl
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked = _isBookmarked.asStateFlow()

    private val _photoDetails = MutableStateFlow<Photo?>(null)
    val photoDetails = _photoDetails.asStateFlow()
    private val _photoLoadError = MutableStateFlow<String?>(null)
    val photoLoadError = _photoLoadError.asStateFlow()

    fun loadPhotoFromBookmark(photoId: Int) {
        viewModelScope.launch {
            _isLoading.update { true }
            val bookmark = repository.getBookmarkById(photoId)
            if (bookmark != null) {
                _photoDetails.update { bookmark }
                _photoLoadError.update { null }
                _isLoading.update { false }
            } else {
                _photoLoadError.update { "Image not found in bookmarks" }
                _isLoading.update { false }
            }
        }
    }
    fun loadPhotoDetails(photoId: Int) {
        viewModelScope.launch {
            _isLoading.update { true }
            when (val result = repository.getPhotoDetails(photoId)) {
                is Resource.Success -> {
                    _photoDetails.update { result.data }
                    _photoLoadError.update { null }
                    _isLoading.update { false }
                }
                is Resource.Error -> {
                    _photoLoadError.update { result.message ?: "Failed to load image" }
                    _isLoading.update { false }
                }
                else -> {}
            }
        }
    }

    fun toggleBookmark(photo: Photo) {
        viewModelScope.launch {
            if (_isBookmarked.value) {
                repository.removeBookmark(photo.id)
                _isBookmarked.update { false }
            } else {
                repository.addBookmark(photo)
                _isBookmarked.update { true }
            }
        }
    }

    fun downloadImage(context: Context, imageUrl: String) {
        viewModelScope.launch(Dispatchers.IO) {  // ← Явно указываем IO поток
            _downloadState.update { DownloadState.Loading }
            try {
                Log.d("Download", "Starting download from: $imageUrl")

                val client = OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                val request = Request.Builder().url(imageUrl).build()
                val response = client.newCall(request).execute()

                Log.d("Download", "Response code: ${response.code}")

                if (response.isSuccessful) {
                    val bitmap = BitmapFactory.decodeStream(response.body?.byteStream())
                    if (bitmap == null) {
                        Log.e("Download", "Failed to decode bitmap")
                        withContext(Dispatchers.Main) {
                            _downloadState.update { DownloadState.Error("Failed to decode image") }
                        }
                        return@launch
                    }

                    Log.d("Download", "Bitmap created, size: ${bitmap.width}x${bitmap.height}")

                    val saved = saveImageToGallery(context, bitmap)
                    Log.d("Download", "Image saved: $saved")

                    withContext(Dispatchers.Main) {
                        if (saved) {
                            _downloadState.update { DownloadState.Success }
                        } else {
                            _downloadState.update { DownloadState.Error("Failed to save image") }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _downloadState.update { DownloadState.Error("Download failed: ${response.code}") }
                    }
                }
            } catch (e: IOException) {
                Log.e("Download", "IO Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _downloadState.update { DownloadState.Error(e.message ?: "Network error") }
                }
            } catch (e: Exception) {
                Log.e("Download", "Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _downloadState.update { DownloadState.Error(e.message ?: "Unknown error") }
                }
            }
        }
    }

    private fun saveImageToGallery(context: Context, bitmap: android.graphics.Bitmap): Boolean {
        return try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "pexels_${System.currentTimeMillis()}.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PexelsApp")
            }

            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            Log.d("Download", "URI: $uri")

            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, outputStream)
                    outputStream.flush()
                    Log.d("Download", "Image compressed and written successfully")
                    return true
                }
            }
            Log.e("Download", "URI is null")
            false
        } catch (e: Exception) {
            Log.e("Download", "Save error: ${e.message}", e)
            e.printStackTrace()
            false
        }
    }

    fun resetDownloadState() {
        _downloadState.update { DownloadState.Idle }
    }

    sealed class DownloadState {
        object Idle : DownloadState()
        object Loading : DownloadState()
        object Success : DownloadState()
        data class Error(val message: String) : DownloadState()
    }

    fun checkBookmarkStatus(photoId: Int) {
        viewModelScope.launch {
            val bookmarked = repository.isBookmarked(photoId)
            _isBookmarked.update { bookmarked }
        }
    }
}