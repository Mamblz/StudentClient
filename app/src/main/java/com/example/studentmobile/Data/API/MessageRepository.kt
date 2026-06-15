package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.Model.Message

class MessageRepository(private val apiService: ApiService) {

    suspend fun getUnreadCount(userId: Int): Int {
        return try {
            val messages = apiService.getMessagesByUser(userId)
            messages.count { !it.isRead && it.recipientId == userId }
        } catch (e: Exception) {
            Log.e("MessageRepository", "Ошибка загрузки сообщений: ${e.message}")
            0
        }
    }

    suspend fun getMessagesByUser(userId: Int): List<Message> {
        return try {
            apiService.getMessagesByUser(userId)
        } catch (e: Exception) {
            Log.e("MessageRepository", "Ошибка загрузки сообщений: ${e.message}")
            emptyList()
        }
    }
}