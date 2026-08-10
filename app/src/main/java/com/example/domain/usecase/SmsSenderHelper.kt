package com.example.domain.usecase

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import java.util.UUID

class SmsSenderHelper(private val context: Context) {

    fun sendSms(phone: String, message: String): Result<String> {
        return try {
            val messageId = UUID.randomUUID().toString()
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(phone, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(phone, null, message, null, null)
            }

            Result.success(messageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
