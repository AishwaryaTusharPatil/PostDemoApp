package com.example.postdemoapp.data.local.database

import com.example.postdemoapp.data.local.dao.PostDao
import com.example.postdemoapp.data.local.entity.PostEntity
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PostEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PostDatabase : RoomDatabase() {

    abstract fun postDao(): PostDao
}