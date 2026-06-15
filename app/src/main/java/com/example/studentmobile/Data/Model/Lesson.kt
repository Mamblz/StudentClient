package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Lesson(
    val id: Int,
    @SerializedName("moduleId")
    val moduleId: Int,
    val title: String,
    @SerializedName("contentType")
    val contentType: String? = null,
    val content: String? = null,
    @SerializedName("videoUrl")
    val videoUrl: String? = null,
    @SerializedName("orderIndex")
    val orderIndex: Int = 0,
    @SerializedName("createdAt")
    val createdAt: String? = null
)