package dev.zaidaziz.shared.data.network

import dev.zaidaziz.shared.data.model.Album
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AlbumService(private val httpClient: HttpClient) {

    suspend fun getAllAlbums(): List<Album> =
        makeRequest("albums")

    suspend fun getAlbumById(albumId: Int): Album =
        makeRequest("albums/$albumId")

    suspend fun getAlbumsByUserId(userId: Int): List<Album> =
        makeRequest("users/$userId/albums")

    suspend fun getAlbumsByUserIdQuery(userId: Int): List<Album> =
        makeRequest("albums") {
            parameter("userId", userId)
        }

    private suspend inline fun <reified T> makeRequest(
        endpoint: String
    ): T = httpClient.get("$BASE_URL$endpoint").body()

    private suspend inline fun <reified T> makeRequest(
        endpoint: String,
        crossinline block: suspend HttpRequestBuilder.() -> Unit
    ): T = httpClient.get("$BASE_URL$endpoint") {
        block()
    }.body()

    companion object {
        private const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}
