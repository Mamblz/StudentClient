package com.example.studentmobile.Data.Repository

sealed class Result<out T> {
    data class Loading(val isLoading: Boolean = true) : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}