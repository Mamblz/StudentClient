package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.Model.Assignment
import com.example.studentmobile.Data.Repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class AssignmentRepository(private val apiService: ApiService) {

    suspend fun getAssignmentsByCourse(courseId: Int): Flow<Result<List<Assignment>>> = flow {
        emit(Result.Loading())
        try {
            val response = apiService.getAssignmentsByCourse(courseId)
            emit(Result.Success(response))
        } catch (e: HttpException) {
            emit(Result.Error("Ошибка сервера: ${e.code()}"))
        } catch (e: IOException) {
            emit(Result.Error("Ошибка сети"))
        } catch (e: Exception) {
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }

    suspend fun getAssignmentsByCourses(courseIds: List<Int>): List<Assignment> {
        val allAssignments = mutableListOf<Assignment>()
        for (courseId in courseIds) {
            try {
                val assignments = apiService.getAssignmentsByCourse(courseId)
                allAssignments.addAll(assignments)
            } catch (e: Exception) {
                Log.e("AssignmentRepository", "Ошибка загрузки заданий для курса $courseId: ${e.message}")
            }
        }
        return allAssignments
    }
}