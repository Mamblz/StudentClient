package com.example.studentmobile.Data.Repository

import android.util.Log
import com.example.studentmobile.Data.API.ApiService
import com.example.studentmobile.Data.Model.LoginRequest
import com.example.studentmobile.Data.Model.User
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(private val apiService: ApiService) {

    companion object {
        private const val TAG = "AuthRepository"
    }

    suspend fun login(email: String, password: String): Flow<Result<User>> = flow {
        emit(Result.Loading())
        try {
            Log.d(TAG, "Попытка входа: email=$email")
            val request = LoginRequest(email, password)
            val user = apiService.login(request)

            SessionManager.saveUser(user)

            Log.d(TAG, "Ответ получен: user=${user.email}, fullName=${user.fullName}, groupId=${user.groupId}")
            emit(Result.Success(user))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e(TAG, "HTTP ошибка: ${e.code()}, тело: $errorBody")
            val message = when(e.code()) {
                401 -> "Неверный email или пароль"
                404 -> "Сервис не найден"
                else -> "Ошибка сервера: ${e.message()}"
            }
            emit(Result.Error(message))
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети", e)
            emit(Result.Error("Ошибка сети. Проверьте подключение"))
        } catch (e: Exception) {
            Log.e(TAG, "Неизвестная ошибка", e)
            emit(Result.Error("Ошибка: ${e.message}"))
        }
    }
}