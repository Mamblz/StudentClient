package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.Model.Lesson

class LessonRepository(private val apiService: ApiService) {

    suspend fun getLessonsByModule(moduleId: Int): List<Lesson> {
        return try {
            apiService.getLessonsByModule(moduleId)
        } catch (e: Exception) {
            Log.e("LessonRepository", "Ошибка загрузки уроков для модуля $moduleId: ${e.message}")
            emptyList()
        }
    }

    suspend fun getLessonsForCourses(courseIds: List<Int>): List<Lesson> {
        val allLessons = mutableListOf<Lesson>()
        for (courseId in courseIds) {
            try {
                val modules = apiService.getModulesByCourse(courseId)
                for (module in modules) {
                    if (module.lessons.isNotEmpty()) {
                        allLessons.addAll(module.lessons)
                    }
                }
            } catch (e: Exception) {
                Log.e("LessonRepository", "Ошибка загрузки уроков для курса $courseId: ${e.message}")
            }
        }
        return allLessons
    }
}