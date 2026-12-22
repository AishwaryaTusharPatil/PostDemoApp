package com.example.postdemoapp.data.repository

import com.example.postdemoapp.data.local.entity.PostEntity
import com.example.postdemoapp.data.remote.dto.PostDto
import com.example.postdemoapp.domain.model.Post

fun PostEntity.toDomain(): Post {
    return Post(
        userId = userId,
        id = id,
        title = title,
        body = body,
        isFavorite = isFavorite
    )
}

fun Post.toEntity(): PostEntity {
    return PostEntity(
        userId = userId,
        id = id,
        title = title,
        body = body,
        isFavorite = isFavorite
    )
}

fun PostDto.toEntity(): PostEntity {
    return PostEntity(
        userId = userId,
        id = id,
        title = title,
        body = body,
        isFavorite = false
    )
}