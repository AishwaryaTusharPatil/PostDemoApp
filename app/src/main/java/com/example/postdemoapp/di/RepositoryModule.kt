package com.example.postdemoapp.di

import com.example.postdemoapp.data.repository.PostRepositoryImpl
import com.example.postdemoapp.domain.repository.PostRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPostRepository(
        implementation: PostRepositoryImpl
    ): PostRepository
}