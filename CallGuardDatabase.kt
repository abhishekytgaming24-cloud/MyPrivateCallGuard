package com.privateguard.callguard.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WhitelistEntry::class, BlockedCallEntry::class],
    version = 1,
    exportSchema = false
)
abstract class CallGuardDatabase : RoomDatabase() {

    abstract fun whitelistDao(): WhitelistDao
    abstract fun blockedCallDao(): BlockedCallDao

    companion object {
        @Volatile
        private var INSTANCE: CallGuardDatabase? = null

        fun getInstance(context: Context): CallGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CallGuardDatabase::class.java,
                    "call_guard.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
