package com.example.pexelsapp.di

import android.content.Context
import com.example.pexelsapp.data.local.AppDatabase
import com.example.pexelsapp.data.remote.PexelsApi
import com.example.pexelsapp.data.remote.RetrofitInstance
import com.example.pexelsapp.data.repository.PhotoRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePexelsApi(): PexelsApi = RetrofitInstance.api

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun providePhotoRepository(
        api: PexelsApi,
        database: AppDatabase
    ): PhotoRepositoryImpl = PhotoRepositoryImpl(api, database)
}