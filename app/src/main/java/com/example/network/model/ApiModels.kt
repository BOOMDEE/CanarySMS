package com.example.network.model

data class SendSmsRequest(
    val token: String? = null,
    val phone: String? = null,
    val message: String? = null
)

data class SendSmsResponse(
    val success: Boolean,
    val messageId: String? = null,
    val error: String? = null
)

data class GatewayStatusResponse(
    val success: Boolean = true,
    val status: String = "ONLINE",
    val version: String = "1.0.0",
    val todaySmsCount: Int,
    val dailyLimit: Int,
    val simStatus: String
)
