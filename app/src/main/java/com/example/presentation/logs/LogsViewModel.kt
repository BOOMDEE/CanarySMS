package com.example.presentation.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.database.MessageDao
import com.example.database.MessageEntity
import com.example.domain.usecase.SmsSenderHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class LogsViewModel(
    private val messageDao: MessageDao,
    private val smsSenderHelper: SmsSenderHelper
) : ViewModel() {

    val searchQuery = MutableStateFlow("")
    val statusFilter = MutableStateFlow<String?>(null) // null = ALL, "SENT", "FAILED"

    private val _resendStatus = MutableStateFlow<String?>(null)
    val resendStatus: StateFlow<String?> = _resendStatus.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<MessageEntity>> = kotlinx.coroutines.flow.combine(
        searchQuery,
        statusFilter
    ) { query, status ->
        Pair(query.ifBlank { null }, status)
    }.flatMapLatest { (query, status) ->
        messageDao.getFilteredMessagesFlow(status, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setStatusFilter(status: String?) {
        statusFilter.value = status
    }

    fun deleteMessage(id: Long) {
        viewModelScope.launch {
            messageDao.deleteMessageById(id)
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            messageDao.clearAllMessages()
        }
    }

    fun resendMessage(message: MessageEntity) {
        viewModelScope.launch {
            val result = smsSenderHelper.sendSms(message.phone, message.content)
            if (result.isSuccess) {
                val newId = result.getOrDefault(UUID.randomUUID().toString())
                messageDao.insertMessage(
                    MessageEntity(
                        phone = message.phone,
                        content = message.content,
                        status = "SENT",
                        messageId = newId,
                        clientIp = "Resend Action"
                    )
                )
                _resendStatus.value = "Resent successfully to ${message.phone}"
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Resend failed"
                messageDao.insertMessage(
                    MessageEntity(
                        phone = message.phone,
                        content = message.content,
                        status = "FAILED",
                        error = err,
                        messageId = UUID.randomUUID().toString(),
                        clientIp = "Resend Action"
                    )
                )
                _resendStatus.value = "Resend failed: $err"
            }
        }
    }

    fun clearResendStatus() {
        _resendStatus.value = null
    }

    class Factory(
        private val messageDao: MessageDao,
        private val smsSenderHelper: SmsSenderHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LogsViewModel(messageDao, smsSenderHelper) as T
        }
    }
}
