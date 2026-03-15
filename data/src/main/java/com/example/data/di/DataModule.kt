package com.example.data.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.example.data.local.BooksDao
import com.example.data.local.BooksDatabase
import com.example.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {


    companion object{

        private const val BASE_URL = "http://45.90.33.93:8123/api/v1/"
        @Provides
        @Singleton
        fun provideJson() = Json {
            coerceInputValues = true
            ignoreUnknownKeys = true
        }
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
        fun provideBooksDao(database: BooksDatabase) : BooksDao {
            return database.dao()
        }

        @Provides
        @Singleton
        fun provideConverterFactory(json: Json): Converter.Factory {
            return json.asConverterFactory("application/json".toMediaType())
        }

        @Provides
        @Singleton
        fun provideRetrofit(
            converter: Converter.Factory,
            client: OkHttpClient
        ): Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(converter)
                .build()
        }

        @Provides
        @Singleton
        fun provideInterceptor() = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        @Singleton
        @Provides
        fun provideClient(
            interceptor: HttpLoggingInterceptor
        ) = OkHttpClient.Builder()
            .readTimeout(360, TimeUnit.SECONDS)
            .addInterceptor(interceptor)
            .build()

        @Singleton
        @Provides
        fun provideApiService(retrofit: Retrofit): ApiService {
            return retrofit.create(ApiService::class.java)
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