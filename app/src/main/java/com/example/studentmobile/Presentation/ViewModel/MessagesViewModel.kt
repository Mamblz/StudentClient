package com.example.studentmobile.Presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmobile.Data.API.ConversationResponse
import com.example.studentmobile.Data.API.RetrofitClient
import com.example.studentmobile.Data.API.MessageRequest
import com.example.studentmobile.Data.Model.Message
import com.example.studentmobile.Data.Model.User
import com.example.studentmobile.Data.SessionManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConversationItem(
    val user: User,
    val lastMessage: Message,
    val unreadCount: Int = 0
)

class MessagesViewModel : ViewModel() {
    private val _currentUser = MutableStateFlow(SessionManager.getUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _conversations = MutableStateFlow<List<ConversationItem>>(emptyList())
    val conversations: StateFlow<List<ConversationItem>> = _conversations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedChat = MutableStateFlow<User?>(null)
    val selectedChat: StateFlow<User?> = _selectedChat.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private var pollingJob: Job? = null
    private var messagePollingJob: Job? = null

    init {
        startPolling()
    }

    fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            loadConversations()
            while (isActive) {
                delay(30_000)
                loadConversations()
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
        messagePollingJob?.cancel()
        messagePollingJob = null
    }

    fun loadConversations() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = _currentUser.value ?: return@launch

                val response = RetrofitClient.instance.getUserConversations(user.id)

                val conversationItems = response.mapNotNull { conv ->
                    try {
                        ConversationItem(
                            user = conv.user,
                            lastMessage = conv.lastMessage ?: return@mapNotNull null,
                            unreadCount = conv.unreadCount
                        )
                    } catch (e: Exception) {
                        Log.e("MessagesViewModel", "Ошибка обработки диалога: ${e.message}")
                        null
                    }
                }

                _conversations.value = conversationItems
                Log.d("MessagesViewModel", "Загружено диалогов: ${conversationItems.size}")

            } catch (e: Exception) {
                Log.e("MessagesViewModel", "Ошибка загрузки чатов: ${e.message}")
                _conversations.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectChat(user: User) {
        _selectedChat.value = user
        loadMessages(user.id)
        viewModelScope.launch {
            val currentUser = _currentUser.value ?: return@launch
            try {
                RetrofitClient.instance.markConversationAsRead(currentUser.id, user.id)
                loadConversations()
            } catch (e: Exception) {
                Log.e("MessagesViewModel", "Ошибка при отметке прочитанных: ${e.message}")
                loadConversations()
            }
        }
        startMessagePolling(user.id)
    }

    fun clearSelectedChat() {
        _selectedChat.value = null
        _messages.value = emptyList()
        stopMessagePolling()
        loadConversations()
    }

    private fun startMessagePolling(otherUserId: Int) {
        messagePollingJob?.cancel()
        messagePollingJob = viewModelScope.launch {
            while (isActive) {
                delay(5_000)
                loadMessages(otherUserId)
            }
        }
    }

    private fun stopMessagePolling() {
        messagePollingJob?.cancel()
        messagePollingJob = null
    }



    private fun loadMessages(otherUserId: Int) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value ?: return@launch

                val messages = RetrofitClient.instance.getConversation(user.id, otherUserId)
                _messages.value = messages

                Log.d("MessagesViewModel", "Загружено сообщений: ${messages.size}")

            } catch (e: Exception) {
                Log.e("MessagesViewModel", "Ошибка загрузки сообщений: ${e.message}")
                _messages.value = emptyList()
            }
        }
    }

    fun sendMessage(recipientId: Int, messageText: String) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value ?: return@launch

                val request = MessageRequest(
                    senderId = user.id,
                    recipientId = recipientId,
                    message = messageText
                )

                val newMessage = RetrofitClient.instance.sendMessage(request)

                _messages.value = _messages.value + newMessage

                loadConversations()

                Log.d("MessagesViewModel", "Сообщение отправлено")

            } catch (e: Exception) {
                Log.e("MessagesViewModel", "Ошибка отправки сообщения: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
        stopMessagePolling()
    }
}