package com.example.synapps.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.work.WorkManager
import com.example.synapps.data.local.BooksDao
import com.example.synapps.data.local.BooksDatabase
import com.example.synapps.data.remote.ApiService
import com.example.synapps.data.repository.BooksRepositoryImpl
import com.example.synapps.domain.repository.BooksRepository
import com.example.synapps.domain.usecases.LoadBooksUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AppModule {


    @Binds
    @Singleton
    fun bindRepository(repositoryImpl: BooksRepositoryImpl): BooksRepository

    companion object {
        private const val BASE_URL = "http://45.90.33.93:8123/api/v1/"

        @Provides
        @Singleton
        fun provideJson() = Json {
            coerceInputValues = true
            ignoreUnknownKeys = true
        }

        @Provides
        @Singleton
        fun provideConverterFactory(json: Json): Converter.Factory {
            return json.asConverterFactory("application/json".toMediaType())
        }

        @Provides
        @Singleton
        fun provideRetrofit(converter: Converter.Factory): Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(converter)
                .build()
        }

        @Singleton
        @Provides
        fun provideApiService(retrofit: Retrofit): ApiService {
            return retrofit.create(ApiService::class.java)
        }

        @Singleton
        @Provides
        fun provideUseCase(repository: BooksRepository) = LoadBooksUseCase(repository)

        @Singleton
        @Provides
        fun provideDatabase(@ApplicationContext context: Context): BooksDatabase {
            return Room.databaseBuilder(
                name = BooksDatabase.DATABASE_NAME ,
                context = context,
                klass = BooksDatabase::class.java
            ).fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        @Singleton
        @Provides
        fun provideBooksDao(database: BooksDatabase) : BooksDao{
            return database.dao()
        }

        @Singleton
        @Provides
        fun provideWorkManager(
            @ApplicationContext context: Context
        ): WorkManager {
            return WorkManager.getInstance(context)
        }


    }
}