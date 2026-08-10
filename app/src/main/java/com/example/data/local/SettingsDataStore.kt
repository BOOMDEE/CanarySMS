package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "canary_sms_settings")

data class GatewaySettings(
    val serverEnabled: Boolean = true,
    val apiPort: Int = 8080,
    val apiToken: String = "",
    val maxDailyLimit: Int = 500,
    val autoStartBoot: Boolean = true,
    val darkModeOption: String = "SYSTEM",
    val dynamicColor: Boolean = true,
    val rateLimitPerMinute: Int = 30,
    val cloudflareEnabled: Boolean = false,
    val cloudflareTunnelToken: String = "",
    val cloudflareCustomUrl: String = ""
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SERVER_ENABLED = booleanPreferencesKey("server_enabled")
        val API_PORT = intPreferencesKey("api_port")
        val API_TOKEN = stringPreferencesKey("api_token")
        val MAX_DAILY_LIMIT = intPreferencesKey("max_daily_limit")
        val AUTO_START_BOOT = booleanPreferencesKey("auto_start_boot")
        val DARK_MODE_OPTION = stringPreferencesKey("dark_mode_option")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val RATE_LIMIT_PER_MINUTE = intPreferencesKey("rate_limit_per_minute")
        val CLOUDFLARE_ENABLED = booleanPreferencesKey("cloudflare_enabled")
        val CLOUDFLARE_TUNNEL_TOKEN = stringPreferencesKey("cloudflare_tunnel_token")
        val CLOUDFLARE_CUSTOM_URL = stringPreferencesKey("cloudflare_custom_url")
    }

    val settingsFlow: Flow<GatewaySettings> = context.dataStore.data.map { preferences ->
        val token = preferences[Keys.API_TOKEN] ?: "csms_default_key"
        GatewaySettings(
            serverEnabled = preferences[Keys.SERVER_ENABLED] ?: true,
            apiPort = preferences[Keys.API_PORT] ?: 8080,
            apiToken = token,
            maxDailyLimit = preferences[Keys.MAX_DAILY_LIMIT] ?: 500,
            autoStartBoot = preferences[Keys.AUTO_START_BOOT] ?: true,
            darkModeOption = preferences[Keys.DARK_MODE_OPTION] ?: "SYSTEM",
            dynamicColor = preferences[Keys.DYNAMIC_COLOR] ?: true,
            rateLimitPerMinute = preferences[Keys.RATE_LIMIT_PER_MINUTE] ?: 30,
            cloudflareEnabled = preferences[Keys.CLOUDFLARE_ENABLED] ?: false,
            cloudflareTunnelToken = preferences[Keys.CLOUDFLARE_TUNNEL_TOKEN] ?: "",
            cloudflareCustomUrl = preferences[Keys.CLOUDFLARE_CUSTOM_URL] ?: ""
        )
    }

    suspend fun getSettings(): GatewaySettings {
        val current = settingsFlow.first()
        if (current.apiToken == "csms_default_key") {
            val newToken = generateRandomToken()
            setApiToken(newToken)
            return current.copy(apiToken = newToken)
        }
        return current
    }

    suspend fun setServerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SERVER_ENABLED] = enabled }
    }

    suspend fun setApiPort(port: Int) {
        context.dataStore.edit { it[Keys.API_PORT] = port }
    }

    suspend fun setApiToken(token: String) {
        context.dataStore.edit { it[Keys.API_TOKEN] = token }
    }

    suspend fun setMaxDailyLimit(limit: Int) {
        context.dataStore.edit { it[Keys.MAX_DAILY_LIMIT] = limit }
    }

    suspend fun setAutoStartBoot(autoStart: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_START_BOOT] = autoStart }
    }

    suspend fun setDarkModeOption(mode: String) {
        context.dataStore.edit { it[Keys.DARK_MODE_OPTION] = mode }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setCloudflareEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUDFLARE_ENABLED] = enabled }
    }

    suspend fun setCloudflareTunnelToken(token: String) {
        context.dataStore.edit { it[Keys.CLOUDFLARE_TUNNEL_TOKEN] = token }
    }

    suspend fun setCloudflareCustomUrl(url: String) {
        context.dataStore.edit { it[Keys.CLOUDFLARE_CUSTOM_URL] = url }
    }

    fun generateRandomToken(): String {
        return "csms_" + UUID.randomUUID().toString().replace("-", "").take(16)
    }
}
