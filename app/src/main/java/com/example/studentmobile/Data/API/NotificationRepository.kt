package com.example.studentmobile.Data.API

import android.util.Log
import com.example.studentmobile.Data.API.ApiService
import com.example.studentmobile.Data.Model.Notification

class NotificationRepository(private val apiService: ApiService) {

    suspend fun getNotificationsByUser(userId: Int): List<Notification> {
        return try {
            apiService.getNotificationsByUser(userId)
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Ошибка загрузки уведомлений: ${e.message}")
            emptyList()
        }
    }

    suspend fun getUnreadCount(userId: Int): Int {
        return try {
            val notifications = apiService.getNotificationsByUser(userId)
            notifications.count { !it.isRead }
        } catch (e: Exception) {
            0
        }
    }
}