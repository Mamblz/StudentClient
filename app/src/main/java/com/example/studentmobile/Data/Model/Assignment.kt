package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName
import java.util.Date

data class Assignment(
    val id: Int,
    val title: String,
    val description: String? = null,
    @SerializedName("course_id")
    val courseId: Int,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("max_score")
    val maxScore: Int = 100,
    @SerializedName("time_limit_minutes")
    val timeLimitMinutes: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("due_date")
    val dueDate: String? = null,
    val course: Course? = null,
    val questions: List<Question> = emptyList()
)