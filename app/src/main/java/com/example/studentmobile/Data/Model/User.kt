package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val email: String,
    @SerializedName("fullName")
    val fullName: String,
    @SerializedName("roleId")
    val roleId: Int,
    @SerializedName("groupId")
    val groupId: Int? = null,
    @SerializedName("isActive")
    val isActive: Boolean = true,
    @SerializedName("avatarPath")
    val avatarPath: String? = null,
    val role: Role? = null,
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null
)

data class Role(
    val id: Int,
    val name: String,
    val description: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)