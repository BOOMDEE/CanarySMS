package com.example.domain.usecase

import com.example.database.MessageDao
import com.example.database.RequestLogDao
import java.util.Calendar

class RateLimiter(
    private val messageDao: MessageDao,
    private val requestLogDao: RequestLogDao
) {

    suspend fun checkRateLimit(clientIp: String, rateLimitPerMinute: Int, maxDailyLimit: Int): RateLimitResult {
        // Check daily count
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        val todayCount = messageDao.getTodayMessageCount(startOfDay)

        if (todayCount >= maxDailyLimit) {
            return RateLimitResult.Exceeded("Daily limit reached ($todayCount / $maxDailyLimit messages)")
        }

        // Check per-minute count
        val oneMinuteAgo = System.currentTimeMillis() - 60_000
        val requestsLastMinute = requestLogDao.getRequestCountFromIpSince(clientIp, oneMinuteAgo)

        if (requestsLastMinute >= rateLimitPerMinute) {
            return RateLimitResult.Exceeded("Rate limit exceeded ($requestsLastMinute requests in last minute, max $rateLimitPerMinute)")
        }

        return RateLimitResult.Allowed
    }
}

sealed class RateLimitResult {
    object Allowed : RateLimitResult()
    data class Exceeded(val reason: String) : RateLimitResult()
}
