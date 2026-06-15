package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Submission(
    val id: Int,
    @SerializedName("studentId")
    val studentId: Int,
    @SerializedName("assignmentId")
    val assignmentId: Int,
    val answer: String? = null,
    val score: Int? = null,
    val feedback: String? = null,
    val status: String? = null,
    @SerializedName("submittedAt")
    val submittedAt: String? = null,
    @SerializedName("reviewedAt")
    val reviewedAt: String? = null,
    @SerializedName("reviewedBy")
    val reviewedBy: Int? = null,
    val assignment: Assignment? = null
)
