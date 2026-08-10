package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phone: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String, // "PENDING", "SENT", "FAILED"
    val error: String? = null,
    val messageId: String,
    val clientIp: String? = null
)
