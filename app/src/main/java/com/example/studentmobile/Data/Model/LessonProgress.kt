package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class LessonProgress(
    val id: Int,
    @SerializedName("studentId")
    val studentId: Int,
    @SerializedName("lessonId")
    val lessonId: Int,
    @SerializedName("isCompleted")
    val isCompleted: Boolean = false,
    @SerializedName("completedAt")
    val completedAt: String? = null,
    val lesson: Lesson? = null
)