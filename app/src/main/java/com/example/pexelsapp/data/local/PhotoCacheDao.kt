package com.example.pexelsapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PhotoCacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(photos: List<PhotoCacheEntity>)

    @Query("SELECT * FROM photo_cache")
    suspend fun getAllPhotos(): List<PhotoCacheEntity>

    @Query("DELETE FROM photo_cache")
    suspend fun clearAll()
}