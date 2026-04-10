package com.example.pexelsapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [BookmarkEntity::class, PhotoCacheEntity::class, CollectionCacheEntity::class],
    version = 4,  // ← увеличиваем до 4
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun photoCacheDao(): PhotoCacheDao
    abstract fun collectionCacheDao(): CollectionCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `photo_cache` (
                        `id` INTEGER PRIMARY KEY NOT NULL,
                        `photographer` TEXT NOT NULL,
                        `originalUrl` TEXT NOT NULL,
                        `largeUrl` TEXT NOT NULL,
                        `mediumUrl` TEXT NOT NULL,
                        `smallUrl` TEXT NOT NULL,
                        `alt` TEXT
                    )
                """)
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `collection_cache` (
                        `id` TEXT PRIMARY KEY NOT NULL,
                        `title` TEXT NOT NULL,
                        `coverPhotoId` INTEGER NOT NULL,
                        `coverPhotographer` TEXT NOT NULL,
                        `coverOriginalUrl` TEXT NOT NULL,
                        `coverLargeUrl` TEXT NOT NULL,
                        `coverMediumUrl` TEXT NOT NULL,
                        `coverSmallUrl` TEXT NOT NULL,
                        `coverAlt` TEXT,
                        `photosCount` INTEGER NOT NULL
                    )
                """)
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE photo_cache ADD COLUMN timestamp INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE collection_cache ADD COLUMN timestamp INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pexels_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}