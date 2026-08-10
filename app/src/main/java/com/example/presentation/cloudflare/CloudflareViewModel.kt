package com.example.presentation.cloudflare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.network.IpUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CloudflareUiState(
    val enabled: Boolean = false,
    val token: String = "",
    val customUrl: String = "",
    val localIp: String = "127.0.0.1",
    val apiPort: Int = 8080
)

class CloudflareViewModel(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val uiState: StateFlow<CloudflareUiState> = settingsDataStore.settingsFlow
        .map { settings ->
            CloudflareUiState(
                enabled = settings.cloudflareEnabled,
                token = settings.cloudflareTunnelToken,
                customUrl = settings.cloudflareCustomUrl,
                localIp = IpUtils.getLocalIpAddress(),
                apiPort = settings.apiPort
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CloudflareUiState()
        )

    fun setTunnelEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setCloudflareEnabled(enabled)
        }
    }

    fun setTunnelToken(token: String) {
        viewModelScope.launch {
            settingsDataStore.setCloudflareTunnelToken(token)
        }
    }

    fun setCustomUrl(url: String) {
        viewModelScope.launch {
            settingsDataStore.setCloudflareCustomUrl(url)
        }
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CloudflareViewModel(settingsDataStore) as T
        }
    }
}
