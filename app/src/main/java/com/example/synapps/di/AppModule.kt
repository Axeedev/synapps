package com.example.synapps.di

import android.content.Context
import androidx.work.WorkManager
import com.example.data.repository.BooksRepositoryImpl
import com.example.domain.repository.BooksRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AppModule {


    @Binds
    @Singleton
    fun bindRepository(repositoryImpl: BooksRepositoryImpl): BooksRepository

    companion object {

        @Singleton
        @Provides
        fun provideWorkManager(
            @ApplicationContext context: Context
        ): WorkManager {
            return WorkManager.getInstance(context)
        }


    }
}