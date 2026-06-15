package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Question(
    val id: Int,
    @SerializedName("assignmentId")
    val assignmentId: Int? = null,
    @SerializedName("questionText")
    val questionText: String? = null,
    @SerializedName("questionType")
    val questionType: String? = null,
    val points: Int = 1,
    @SerializedName("orderIndex")
    val orderIndex: Int = 0,
    @SerializedName("answerOptions")
    val answerOptions: List<AnswerOption>? = emptyList()
)

data class AnswerOption(
    val id: Int,
    @SerializedName("questionId")
    val questionId: Int? = null,
    @SerializedName("optionText")
    val optionText: String? = null,
    @SerializedName("isCorrect")
    val isCorrect: Boolean = false
)