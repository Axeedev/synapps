package com.example.impl.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.example.impl.local.BooksDao
import com.example.impl.local.BooksDatabase
import com.example.impl.remote.ApiService
import com.example.impl.remote.Auth
import com.example.impl.remote.AuthApiService
import com.example.impl.remote.AuthRetrofit
import com.example.impl.remote.Common
import com.example.impl.remote.CommonRetrofit
import com.example.impl.remote.tokens.AuthInterceptor
import com.example.impl.remote.tokens.TokenAuthenticator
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
import retrofit2.create
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {


    companion object{

        const val BASE_URL = "http://194.226.49.127:8123/api/v1/"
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
        @Auth
        fun provideAuthClient(
            logging: HttpLoggingInterceptor
        ): OkHttpClient {
            return OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()
        }

        @Provides
        @Singleton
        @Common
        fun provideClient(
            interceptor: HttpLoggingInterceptor,
            authInterceptor: AuthInterceptor,
            tokenAuthenticator: TokenAuthenticator
        ): OkHttpClient {
            return OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.MINUTES)
                .addInterceptor(authInterceptor)
                .authenticator(tokenAuthenticator)
                .addInterceptor(interceptor)
                .build()
        }

        @Provides
        @Singleton
        @AuthRetrofit
        fun provideAuthRetrofit(
            converter: Converter.Factory,
            @Auth client: OkHttpClient
        ): Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(converter)
                .build()
        }

        @Provides
        @Singleton
        @CommonRetrofit
        fun provideRetrofit(
            converter: Converter.Factory,
            @Common client: OkHttpClient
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
        fun provideApiService(@CommonRetrofit retrofit: Retrofit): ApiService {
            return retrofit.create(ApiService::class.java)
        }

        @Singleton
        @Provides
        fun provideAuthApiService(@AuthRetrofit retrofit: Retrofit): AuthApiService {
            return retrofit.create()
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