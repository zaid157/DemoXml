package dev.zaidaziz.demoxml.di

import dev.zaidaziz.demoxml.api.ApiService
import dev.zaidaziz.demoxml.api.CommentService
import dev.zaidaziz.demoxml.api.TodoService
import dev.zaidaziz.shared.data.network.AlbumService
import dev.zaidaziz.shared.data.network.createKtorHttpClient
import io.ktor.client.HttpClient
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Koin module for network-related dependencies.
 * Provides Retrofit services, OkHttp client, and Ktor client.
 */
val networkModule = module {

    // Base URL
    single(named("baseUrl")) { "https://jsonplaceholder.typicode.com/" }

    // OkHttp client with logging interceptor
    single {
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
    single<HttpClient> {
        createKtorHttpClient(get())
    }

    // Retrofit instance
    single {
        Retrofit.Builder()
            .baseUrl(get<String>(named("baseUrl")))
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // API Services
    single<ApiService> {
        get<Retrofit>().create(ApiService::class.java)
    }

    single<CommentService> {
        get<Retrofit>().create(CommentService::class.java)
    }

    single<TodoService> {
        get<Retrofit>().create(TodoService::class.java)
    }

    // Ktor-based Album Service
    single {
        AlbumService(get())
    }
}
