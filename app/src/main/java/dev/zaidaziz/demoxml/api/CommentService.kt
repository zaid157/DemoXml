package dev.zaidaziz.demoxml.api

import dev.zaidaziz.demoxml.model.Comment
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentService {
    @GET("comments")
    suspend fun getAllComments(): Response<List<Comment>>

    @GET("comments/{id}")
    suspend fun getCommentById(@Path("id") commentId: Int): Response<Comment>

    @GET("posts/{postId}/comments")
    suspend fun getCommentsByPostId(@Path("postId") postId: Int): Response<List<Comment>>

    @GET("comments")
    suspend fun getCommentsByPostIdQuery(@Query("postId") postId: Int): Response<List<Comment>>
}
