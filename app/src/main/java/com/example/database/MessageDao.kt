package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("SELECT * FROM messages ORDER BY createdAt DESC")
    fun getAllMessagesFlow(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE (:statusFilter IS NULL OR status = :statusFilter) AND (:searchQuery IS NULL OR phone LIKE '%' || :searchQuery || '%' OR content LIKE '%' || :searchQuery || '%') ORDER BY createdAt DESC")
    fun getFilteredMessagesFlow(statusFilter: String?, searchQuery: String?): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentMessagesFlow(limit: Int): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages WHERE createdAt >= :startTimestamp")
    suspend fun getTodayMessageCount(startTimestamp: Long): Int

    @Query("SELECT COUNT(*) FROM messages WHERE createdAt >= :startTimestamp")
    fun getTodayMessageCountFlow(startTimestamp: Long): Flow<Int>

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)

    @Query("DELETE FROM messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: Long): MessageEntity?
}
