package dev.zaidaziz.demoxml.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    val commentService: CommentService by lazy {
        retrofit.create(CommentService::class.java)
    }

    val albumService: dev.zaidaziz.demoxml.api.AlbumService by lazy {
        dev.zaidaziz.demoxml.api.KtorfitProvider.albumService
    }

    val todoService: TodoService by lazy {
        retrofit.create(TodoService::class.java)
    }
}
