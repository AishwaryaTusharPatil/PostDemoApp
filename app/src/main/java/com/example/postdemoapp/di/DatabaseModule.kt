package com.example.postdemoapp.di

import android.content.Context
import androidx.room.Room
import com.example.postdemoapp.data.local.dao.PostDao
import com.example.postdemoapp.data.local.database.PostDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePostDatabase(
        @ApplicationContext context: Context
    ): PostDatabase {
        return Room.databaseBuilder(
            context,
            PostDatabase::class.java,
            "post_database"
        ).build()
    }

    @Provides
    fun providePostDao(
        database: PostDatabase
    ): PostDao {
        return database.postDao()
    }
}