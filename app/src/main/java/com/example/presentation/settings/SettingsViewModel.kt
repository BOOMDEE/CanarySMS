package com.example.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.GatewaySettings
import com.example.data.local.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val settings: StateFlow<GatewaySettings> = settingsDataStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GatewaySettings()
    )

    fun setServerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setServerEnabled(enabled)
        }
    }

    fun setApiPort(port: Int) {
        viewModelScope.launch {
            settingsDataStore.setApiPort(port)
        }
    }

    fun setApiToken(token: String) {
        viewModelScope.launch {
            settingsDataStore.setApiToken(token)
        }
    }

    fun generateNewToken() {
        viewModelScope.launch {
            val newToken = settingsDataStore.generateRandomToken()
            settingsDataStore.setApiToken(newToken)
        }
    }

    fun setMaxDailyLimit(limit: Int) {
        viewModelScope.launch {
            settingsDataStore.setMaxDailyLimit(limit)
        }
    }

    fun setAutoStartBoot(autoStart: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setAutoStartBoot(autoStart)
        }
    }

    fun setDarkModeOption(option: String) {
        viewModelScope.launch {
            settingsDataStore.setDarkModeOption(option)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDynamicColor(enabled)
        }
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsDataStore) as T
        }
    }
}
