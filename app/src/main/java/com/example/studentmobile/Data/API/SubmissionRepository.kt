package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.Model.Submission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import com.example.studentmobile.Data.Repository.Result

class SubmissionRepository(private val apiService: ApiService) {

    suspend fun getSubmissionsByStudent(studentId: Int): Flow<Result<List<Submission>>> = flow {
        emit(Result.Loading())
        try {
            val response = apiService.getSubmissionsByStudent(studentId)
            emit(Result.Success(response))
        } catch (e: HttpException) {
            emit(Result.Error("Ошибка сервера: ${e.code()}"))
        } catch (e: IOException) {
            emit(Result.Error("Ошибка сети"))
        } catch (e: Exception) {
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }

    suspend fun getSubmissionsByStudentSync(studentId: Int): List<Submission> {
        return try {
            apiService.getSubmissionsByStudent(studentId)
        } catch (e: Exception) {
            Log.e("SubmissionRepository", "Ошибка загрузки ответов студента: ${e.message}")
            emptyList()
        }
    }
}