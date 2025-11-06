package dev.zaidaziz.demoxml.api

import dev.zaidaziz.shared.data.network.createKtorHttpClient
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // Shared OkHttp client configuration
    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    // Ktor HttpClient using the same OkHttp configuration
    val httpClient by lazy { createKtorHttpClient(okHttpClient) }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    val commentService: CommentService by lazy {
        retrofit.create(CommentService::class.java)
    }

    val todoService: TodoService by lazy {
        retrofit.create(TodoService::class.java)
    }
    val albumServiceKtor: dev.zaidaziz.shared.data.network.AlbumService by lazy {
        dev.zaidaziz.shared.data.network.AlbumService(httpClient)
    }
}
