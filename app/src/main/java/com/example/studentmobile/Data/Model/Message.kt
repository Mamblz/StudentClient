package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Message(
    val id: Int,
    @SerializedName("senderId")
    val senderId: Int,
    @SerializedName("recipientId")
    val recipientId: Int,
    @SerializedName("message1")
    val message1: String? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("fileUrl")
    val fileUrl: String? = null,
    @SerializedName("isRead")
    val isRead: Boolean = false,
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null,
    val sender: User? = null,
    val recipient: User? = null
) {
    val text: String
        get() = message1 ?: message ?: ""
}