package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Notification(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    val title: String,
    val message: String,
    val type: String = "info",
    @SerializedName("is_read")
    val isRead: Boolean = false,
    @SerializedName("created_at")
    val createdAt: String? = null
)