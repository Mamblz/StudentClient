package com.example.studentmobile.Data.Model

import com.google.gson.annotations.SerializedName

data class Course(
    val id: Int,
    val title: String,
    val description: String? = null,
    @SerializedName("isPublished")
    val isPublished: Boolean = false,
    @SerializedName("groupId")
    val groupId: Int? = null,
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null,
    val progress: Int = 0,
    val assignments: List<Assignment> = emptyList(),
    val modules: List<Module> = emptyList()
)