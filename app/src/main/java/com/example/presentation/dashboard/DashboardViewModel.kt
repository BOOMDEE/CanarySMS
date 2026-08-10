package com.example.presentation.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.database.MessageDao
import com.example.database.MessageEntity
import com.example.domain.model.SimInfo
import com.example.domain.usecase.SimStatusHelper
import com.example.domain.usecase.SmsSenderHelper
import com.example.network.IpUtils
import com.example.network.KtorHttpServer
import com.example.service.GatewayForegroundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

data class DashboardUiState(
    val isServerOnline: Boolean = false,
    val localIp: String = "127.0.0.1",
    val apiPort: Int = 8080,
    val apiToken: String = "",
    val simInfo: SimInfo = SimInfo(),
    val todaySmsCount: Int = 0,
    val maxDailyLimit: Int = 500,
    val recentMessages: List<MessageEntity> = emptyList(),
    val cloudflareEnabled: Boolean = false,
    val cloudflareCustomUrl: String = "",
    val testSmsSending: Boolean = false,
    val testSmsResult: String? = null
)

class DashboardViewModel(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val messageDao: MessageDao,
    private val httpServer: KtorHttpServer,
    private val simStatusHelper: SimStatusHelper,
    private val smsSenderHelper: SmsSenderHelper
) : ViewModel() {

    private val _simInfo = MutableStateFlow(simStatusHelper.getSimInfo())
    val simInfo: StateFlow<SimInfo> = _simInfo.asStateFlow()

    private val _testSmsResult = MutableStateFlow<String?>(null)
    val testSmsResult: StateFlow<String?> = _testSmsResult.asStateFlow()

    private val _testSmsSending = MutableStateFlow(false)
    val testSmsSending: StateFlow<Boolean> = _testSmsSending.asStateFlow()

    private val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private val baseServerAndSettingsFlow = combine(
        httpServer.isServerRunning,
        settingsDataStore.settingsFlow,
        _simInfo
    ) { isRunning, settings, sim ->
        Triple(isRunning, settings, sim)
    }

    private val dbDataFlow = combine(
        messageDao.getTodayMessageCountFlow(calendar.timeInMillis),
        messageDao.getRecentMessagesFlow(5)
    ) { count, msgs ->
        Pair(count, msgs)
    }

    private val testStatusFlow = combine(
        _testSmsSending,
        _testSmsResult
    ) { sending, result ->
        Pair(sending, result)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        baseServerAndSettingsFlow,
        dbDataFlow,
        testStatusFlow
    ) { (isRunning, settings, sim), (todayCount, recentMsgs), (sending, result) ->
        DashboardUiState(
            isServerOnline = isRunning,
            localIp = IpUtils.getLocalIpAddress(),
            apiPort = settings.apiPort,
            apiToken = settings.apiToken,
            simInfo = sim,
            todaySmsCount = todayCount,
            maxDailyLimit = settings.maxDailyLimit,
            recentMessages = recentMsgs,
            cloudflareEnabled = settings.cloudflareEnabled,
            cloudflareCustomUrl = settings.cloudflareCustomUrl,
            testSmsSending = sending,
            testSmsResult = result
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun toggleGatewayServer(enable: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setServerEnabled(enable)
            if (enable) {
                GatewayForegroundService.startService(context)
            } else {
                GatewayForegroundService.stopService(context)
            }
        }
    }

    fun refreshSimStatus() {
        _simInfo.value = simStatusHelper.getSimInfo()
    }

    fun sendTestSms(phone: String, message: String) {
        if (phone.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            _testSmsSending.value = true
            _testSmsResult.value = null

            val result = smsSenderHelper.sendSms(phone, message)
            if (result.isSuccess) {
                val msgId = result.getOrDefault(UUID.randomUUID().toString())
                messageDao.insertMessage(
                    MessageEntity(
                        phone = phone,
                        content = message,
                        status = "SENT",
                        messageId = msgId,
                        clientIp = "Local Test UI"
                    )
                )
                _testSmsResult.value = "Success! Message ID: $msgId"
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Failed to send SMS"
                messageDao.insertMessage(
                    MessageEntity(
                        phone = phone,
                        content = message,
                        status = "FAILED",
                        error = err,
                        messageId = UUID.randomUUID().toString(),
                        clientIp = "Local Test UI"
                    )
                )
                _testSmsResult.value = "Error: $err"
            }
            _testSmsSending.value = false
        }
    }

    fun clearTestResult() {
        _testSmsResult.value = null
    }

    class Factory(
        private val context: Context,
        private val settingsDataStore: SettingsDataStore,
        private val messageDao: MessageDao,
        private val httpServer: KtorHttpServer,
        private val simStatusHelper: SimStatusHelper,
        private val smsSenderHelper: SmsSenderHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(
                context, settingsDataStore, messageDao, httpServer, simStatusHelper, smsSenderHelper
            ) as T
        }
    }
}
