package com.example.pexelsapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :photoId")
    suspend fun delete(photoId: Int)

    @Query("SELECT * FROM bookmarks WHERE id = :photoId")
    suspend fun getBookmark(photoId: Int): BookmarkEntity?

    @Query("SELECT COUNT(*) FROM bookmarks WHERE id = :photoId")
    suspend fun isBookmarked(photoId: Int): Int

    @Query("SELECT * FROM bookmarks")
    fun getAllBookmarksFlow(): Flow<List<BookmarkEntity>>
}