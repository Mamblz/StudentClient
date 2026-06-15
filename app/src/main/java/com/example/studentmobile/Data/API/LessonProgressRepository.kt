package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.API.ApiService
import com.example.studentmobile.Data.Model.LessonProgress

class LessonProgressRepository(private val apiService: ApiService) {

    suspend fun getLessonProgressByStudent(studentId: Int): List<LessonProgress> {
        return try {
            apiService.getLessonProgressByStudent(studentId)
        } catch (e: Exception) {
            Log.e("LessonProgressRepository", "Ошибка загрузки прогресса: ${e.message}")
            emptyList()
        }
    }
}