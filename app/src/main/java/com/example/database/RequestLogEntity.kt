package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "request_logs")
data class RequestLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val clientIp: String,
    val endpoint: String,
    val success: Boolean,
    val statusCode: Int
)
