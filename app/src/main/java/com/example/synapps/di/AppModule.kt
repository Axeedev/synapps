package com.example.synapps.di

import com.example.domain.repository.BooksRepository
import com.example.impl.repository.BooksRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AppModule {


    @Binds
    @Singleton
    fun bindRepository(repositoryImpl: BooksRepositoryImpl): BooksRepository

    companion object {

    }
}