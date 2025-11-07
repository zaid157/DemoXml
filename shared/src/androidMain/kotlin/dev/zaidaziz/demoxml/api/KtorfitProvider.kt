package dev.zaidaziz.demoxml.api

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object KtorfitProvider {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val httpClient by lazy {
        KtorfitClient.createHttpClient(OkHttp.create {
            preconfigured = okHttpClient
        })
    }

    private val ktorfit: Ktorfit by lazy {
        KtorfitClient.createKtorfit(httpClient)
    }

    val albumService: AlbumService by lazy {
        KtorfitClient.getAlbumService(ktorfit)
    }
}
