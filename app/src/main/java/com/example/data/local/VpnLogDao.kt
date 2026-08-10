package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.VpnLog
import kotlinx.coroutines.flow.Flow

@Dao
interface VpnLogDao {
    @Query("SELECT * FROM vpn_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllLogs(): Flow<List<VpnLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: VpnLog)

    @Query("DELETE FROM vpn_logs")
    suspend fun clearLogs()
}
