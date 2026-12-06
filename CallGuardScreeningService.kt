package com.privateguard.callguard.service

import android.telecom.Call
import android.telecom.CallScreeningService
import com.privateguard.callguard.CallGuardApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class CallGuardScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        // 1. Never screen outgoing calls — respond immediately
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, allowCallResponse())
            return
        }

        val app = application as CallGuardApplication
        val repository = app.repository

        // 2. If Call Guard is toggled OFF, allow immediately with zero delay
        if (!repository.isBlockingEnabled()) {
            respondToCall(callDetails, allowCallResponse())
            return
        }

        val incomingNumber = callDetails.handle?.schemeSpecificPart?.trim().orEmpty()

        // 3. Evaluate whitelist within a strict 2500ms budget (Android enforces a 5000ms ceiling)
        serviceScope.launch {
            val isAllowed = withTimeoutOrNull(SCREENING_TIMEOUT_MS) {
                if (incomingNumber.isBlank()) {
                    false
                } else {
                    repository.isNumberWhitelisted(incomingNumber)
                }
            } ?: true // Fail-open only if storage stalls beyond timeout

            if (isAllowed) {
                respondToCall(callDetails, allowCallResponse())
            } else {
                respondToCall(callDetails, rejectCallResponse())
                // Log locally after responding so call rejection happens instantaneously
                repository.logBlockedCall(incomingNumber)
            }
        }
    }

    private fun allowCallResponse(): CallResponse {
        return CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSilenceCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
    }

    private fun rejectCallResponse(): CallResponse {
        return CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSkipNotification(true)
            .setSkipCallLog(false)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val SCREENING_TIMEOUT_MS = 2500L
    }
}
