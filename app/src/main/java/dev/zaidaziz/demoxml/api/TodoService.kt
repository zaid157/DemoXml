package dev.zaidaziz.demoxml.api

import dev.zaidaziz.demoxml.model.Todo
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TodoService {
    @GET("todos")
    suspend fun getAllTodos(): Response<List<Todo>>

    @GET("todos/{id}")
    suspend fun getTodoById(@Path("id") todoId: Int): Response<Todo>

    @GET("users/{userId}/todos")
    suspend fun getTodosByUserId(@Path("userId") userId: Int): Response<List<Todo>>

    @GET("todos")
    suspend fun getTodosByUserIdQuery(@Query("userId") userId: Int): Response<List<Todo>>

    @GET("todos")
    suspend fun getTodosByCompleted(@Query("completed") completed: Boolean): Response<List<Todo>>
}
