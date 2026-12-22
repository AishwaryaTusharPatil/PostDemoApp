package com.example.postdemoapp.data.remote.api

import com.example.postdemoapp.data.remote.dto.PostDto
import retrofit2.http.GET

interface PostApiService {

    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}