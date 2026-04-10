package com.example.pexelsapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CollectionCacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(collections: List<CollectionCacheEntity>)

    @Query("SELECT * FROM collection_cache")
    suspend fun getAllCollections(): List<CollectionCacheEntity>

    @Query("DELETE FROM collection_cache")
    suspend fun clearAll()
}