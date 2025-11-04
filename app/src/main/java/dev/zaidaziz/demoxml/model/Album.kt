package dev.zaidaziz.demoxml.model

import com.google.gson.annotations.SerializedName

data class Album(
    @SerializedName("id")
    val id: Int,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("title")
    val title: String
)
