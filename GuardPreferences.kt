package com.privateguard.callguard.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GuardPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _blockingEnabled = MutableStateFlow(isBlockingEnabled())
    val blockingEnabled: StateFlow<Boolean> = _blockingEnabled.asStateFlow()

    fun isBlockingEnabled(): Boolean {
        return prefs.getBoolean(KEY_BLOCKING_ENABLED, true)
    }

    fun setBlockingEnabled(enabled: Boolean) {
        prefs.edit(commit = true) {
            putBoolean(KEY_BLOCKING_ENABLED, enabled)
        }
        _blockingEnabled.value = enabled
    }

    companion object {
        private const val PREFS_NAME = "call_guard_prefs"
        private const val KEY_BLOCKING_ENABLED = "blocking_enabled"
    }
}
