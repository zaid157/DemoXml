package dev.zaidaziz.demoxml.api

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import dev.zaidaziz.demoxml.model.Album

interface AlbumService {
    @GET("albums")
    suspend fun getAllAlbums(): List<Album>

    @GET("albums/{id}")
    suspend fun getAlbumById(@Path("id") albumId: Int): Album

    @GET("users/{userId}/albums")
    suspend fun getAlbumsByUserId(@Path("userId") userId: Int): List<Album>

    @GET("albums")
    suspend fun getAlbumsByUserIdQuery(@Query("userId") userId: Int): List<Album>
}
