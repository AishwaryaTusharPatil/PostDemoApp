package com.example.postdemoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.postdemoapp.data.local.entity.PostEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PostDao {

    @Query("SELECT * FROM posts ORDER BY id ASC")
    abstract fun observePosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isFavorite = 1 ORDER BY id ASC")
    abstract fun observeFavoritePosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertIfAbsent(post: PostEntity)

    @Query("""
        UPDATE posts
        SET userId = :userId,
            title = :title,
            body = :body
        WHERE id = :id
    """)
    abstract suspend fun updatePostContent(
        id: Int,
        userId: Int,
        title: String,
        body: String
    )

    @Transaction
    open suspend fun refreshPosts(posts: List<PostEntity>) {
        posts.forEach { post ->
            insertIfAbsent(post)

            updatePostContent(
                id = post.id,
                userId = post.userId,
                title = post.title,
                body = post.body
            )
        }
    }

    @Query("""
        UPDATE posts
        SET isFavorite = NOT isFavorite
        WHERE id = :postId
    """)
    abstract suspend fun toggleFavorite(postId: Int)

    @Query("""
        UPDATE posts
        SET isFavorite = 0
        WHERE id = :postId
    """)
    abstract suspend fun removeFavorite(postId: Int)
}