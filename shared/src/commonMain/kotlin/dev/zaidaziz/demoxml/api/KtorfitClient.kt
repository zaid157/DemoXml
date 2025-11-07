package dev.zaidaziz.demoxml.api

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object KtorfitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    fun createHttpClient(engine: io.ktor.client.engine.HttpClientEngine): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = true
                })
            }
        }
    }

    fun createKtorfit(httpClient: HttpClient): Ktorfit {
        return Ktorfit.Builder()
            .httpClient(httpClient)
            .baseUrl(BASE_URL)
            .build()
    }

    fun getAlbumService(ktorfit: Ktorfit): AlbumService {
        return ktorfit.create()
    }
}
