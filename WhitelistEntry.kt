package com.privateguard.callguard.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "whitelist",
    indices = [
        Index(value = ["normalizedNumber"], unique = true),
        Index(value = ["comparisonKey"])
    ]
)
data class WhitelistEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val phoneNumber: String,
    val normalizedNumber: String,
    val comparisonKey: String,
    val createdAt: Long = System.currentTimeMillis()
)
