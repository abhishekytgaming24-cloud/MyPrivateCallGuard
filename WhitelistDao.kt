package com.privateguard.callguard.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WhitelistDao {

    @Query("SELECT * FROM whitelist ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WhitelistEntry>>

    @Query("SELECT * FROM whitelist")
    suspend fun getAllSync(): List<WhitelistEntry>

    @Query("SELECT * FROM whitelist WHERE comparisonKey = :key OR normalizedNumber = :normalized")
    suspend fun findCandidates(key: String, normalized: String): List<WhitelistEntry>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: WhitelistEntry): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<WhitelistEntry>): List<Long>

    @Update
    suspend fun update(entry: WhitelistEntry)

    @Delete
    suspend fun delete(entry: WhitelistEntry)
}
