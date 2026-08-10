package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: RequestLogEntity)

    @Query("SELECT * FROM request_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogsFlow(): Flow<List<RequestLogEntity>>

    @Query("SELECT COUNT(*) FROM request_logs WHERE clientIp = :ip AND timestamp >= :sinceTimestamp")
    suspend fun getRequestCountFromIpSince(ip: String, sinceTimestamp: Long): Int

    @Query("DELETE FROM request_logs")
    suspend fun clearLogs()
}
