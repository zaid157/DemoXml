package dev.zaidaziz.demoxml.api

import dev.zaidaziz.demoxml.model.Album
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AlbumService {
    @GET("albums")
    suspend fun getAllAlbums(): Response<List<Album>>

    @GET("albums/{id}")
    suspend fun getAlbumById(@Path("id") albumId: Int): Response<Album>

    @GET("users/{userId}/albums")
    suspend fun getAlbumsByUserId(@Path("userId") userId: Int): Response<List<Album>>

    @GET("albums")
    suspend fun getAlbumsByUserIdQuery(@Query("userId") userId: Int): Response<List<Album>>
}
