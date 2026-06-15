package com.example.studentmobile.Data.Repository

import android.util.Log
import com.example.studentmobile.Data.API.ApiService
import com.example.studentmobile.Data.Model.Course
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class CourseRepository(private val apiService: ApiService) {

    suspend fun getCourses(): Flow<Result<List<Course>>> = flow {
        emit(Result.Loading())
        try {
            val response = apiService.getCourses()
            emit(Result.Success(response))
        } catch (e: HttpException) {
            emit(Result.Error("Ошибка сервера: ${e.code()}"))
        } catch (e: IOException) {
            emit(Result.Error("Ошибка сети"))
        } catch (e: Exception) {
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }

    suspend fun getStudentCourses(groupId: Int): Flow<Result<List<Course>>> = flow {
        emit(Result.Loading())
        try {
            Log.d("CourseRepository", "Загрузка курсов для группы: $groupId")

            val courses = apiService.getCoursesByGroup(groupId)

            val publishedCourses = courses.filter { it.isPublished }

            Log.d("CourseRepository", "Найдено курсов: ${publishedCourses.size}")
            publishedCourses.forEach { course ->
                Log.d("CourseRepository", "Курс: ${course.title} (ID: ${course.id})")
            }

            emit(Result.Success(publishedCourses))
        } catch (e: HttpException) {
            Log.e("CourseRepository", "HTTP ошибка: ${e.code()}")
            emit(Result.Error("Ошибка сервера: ${e.code()}"))
        } catch (e: IOException) {
            Log.e("CourseRepository", "Ошибка сети", e)
            emit(Result.Error("Ошибка сети. Проверьте подключение"))
        } catch (e: Exception) {
            Log.e("CourseRepository", "Неизвестная ошибка", e)
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }

    suspend fun getCoursesByStudent(studentId: Int): Flow<Result<List<Course>>> = flow {
        emit(Result.Loading())
        try {
            Log.d("CourseRepository", "Загрузка курсов для студента: $studentId")

            val courses = apiService.getCoursesByStudent(studentId)
            val publishedCourses = courses.filter { it.isPublished }

            Log.d("CourseRepository", "Найдено курсов: ${publishedCourses.size}")
            publishedCourses.forEach { course ->
                Log.d("CourseRepository", "Курс: ${course.title} (ID: ${course.id})")
            }

            emit(Result.Success(publishedCourses))
        } catch (e: HttpException) {
            Log.e("CourseRepository", "HTTP ошибка: ${e.code()}")
            emit(Result.Error("Ошибка сервера: ${e.code()}"))
        } catch (e: IOException) {
            Log.e("CourseRepository", "Ошибка сети", e)
            emit(Result.Error("Ошибка сети. Проверьте подключение"))
        } catch (e: Exception) {
            Log.e("CourseRepository", "Неизвестная ошибка", e)
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }
    suspend fun getStudentCoursesSync(groupId: Int): List<Course> {
        return try {
            val courses = apiService.getCoursesByGroup(groupId)
            courses.filter { it.isPublished }
        } catch (e: Exception) {
            Log.e("CourseRepository", "Ошибка загрузки курсов: ${e.message}")
            emptyList()
        }
    }
}