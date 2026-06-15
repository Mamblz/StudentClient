package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Module(
    val id: Int,
    @SerializedName("courseId")
    val courseId: Int,
    val title: String,
    @SerializedName("orderIndex")
    val orderIndex: Int = 0,
    @SerializedName("createdAt")
    val createdAt: String? = null,
    val course: Course? = null,
    val lessons: List<Lesson> = emptyList()
)