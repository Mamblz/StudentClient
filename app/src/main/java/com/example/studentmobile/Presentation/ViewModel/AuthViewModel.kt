package com.example.studentmobile.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.Repository.AuthRepository
import com.example.studentmobile.Data.Repository.Result
import com.example.studentmobile.Domain.State.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val apiService = RetrofitClient.instance
    private val authRepository = AuthRepository(apiService)

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Введите email и пароль")
            return
        }

        viewModelScope.launch {
            authRepository.login(email, password).collect { result ->
                when (result) {
                    is Result.Loading -> _authState.value = AuthState.Loading
                    is Result.Success -> {
                        _authState.value = AuthState.Success(result.data)
                    }
                    is Result.Error -> {
                        _authState.value = AuthState.Error(result.message)
                    }
                }
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}