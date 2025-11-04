package dev.zaidaziz.demoxml.api

import dev.zaidaziz.demoxml.model.Photo
import dev.zaidaziz.demoxml.model.Post
import dev.zaidaziz.demoxml.model.User
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("posts")
    suspend fun getPosts(): Response<List<Post>>

    @GET("users")
    suspend fun getUsers(): Response<List<User>>

    @GET("photos")
    suspend fun getPhotos(): Response<List<Photo>>
}
