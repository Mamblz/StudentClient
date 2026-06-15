package com.example.studentmobile.Data

import android.content.Context
import android.content.SharedPreferences
import com.example.studentmobile.Data.Model.User
import com.google.gson.Gson

object SessionManager {
    private const val PREF_NAME = "user_session"
    private const val KEY_USER = "current_user"
    private const val KEY_TOKEN = "auth_token"

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit().putString(KEY_USER, userJson).apply()
    }

    fun getUser(): User? {
        val userJson = prefs.getString(KEY_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, User::class.java)
        } else {
            null
        }
    }

    fun getCurrentGroupId(): Int? {
        return getUser()?.groupId
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}