package com.privateguard.callguard.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedCallDao {

    @Query("SELECT * FROM blocked_calls ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<BlockedCallEntry>>

    @Insert
    suspend fun insert(entry: BlockedCallEntry): Long

    @Query("DELETE FROM blocked_calls")
    suspend fun clearAll()
}
