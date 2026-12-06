package com.privateguard.callguard.util

import android.telephony.PhoneNumberUtils

object PhoneNumberMatcher {

    /**
     * Strips formatting characters while preserving a leading '+' if present.
     */
    fun normalizeForStorage(raw: String): String {
        val trimmed = raw.trim()
        val hasLeadingPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasLeadingPlus && digits.isNotEmpty()) "+$digits" else digits
    }

    fun extractDigits(raw: String): String = raw.filter { it.isDigit() }

    /**
     * Generates a comparison key: last 10 digits for standard subscriber numbers,
     * or full digits for shorter numbers/extensions.
     */
    fun comparisonKey(raw: String): String {
        val digits = extractDigits(raw)
        return if (digits.length >= 10) digits.takeLast(10) else digits
    }

    fun isValidPhoneNumber(raw: String): Boolean {
        val digits = extractDigits(raw)
        return digits.length in 3..15
    }

    /**
     * Matches an incoming caller number against a stored whitelist number.
     * Handles international (+91...), trunk prefix (0...), and formatting variations
     * while preventing cross-country false matches when explicit country codes differ.
     */
    @Suppress("DEPRECATION")
    fun isMatch(incomingRaw: String, whitelistedRaw: String): Boolean {
        if (incomingRaw.isBlank() || whitelistedRaw.isBlank()) return false

        val normIncoming = normalizeForStorage(incomingRaw)
        val normWhite = normalizeForStorage(whitelistedRaw)
        if (normIncoming.isEmpty() || normWhite.isEmpty()) return false

        if (normIncoming == normWhite) return true

        // Android framework comparison (handles country/trunk formatting)
        if (PhoneNumberUtils.compare(normIncoming, normWhite)) return true

        val digitsIn = extractDigits(normIncoming)
        val digitsWhite = extractDigits(normWhite)

        // If both have >= 10 digits, avoid false positives across two different explicit country codes
        if (digitsIn.length >= 10 && digitsWhite.length >= 10) {
            val bothExplicitInternational = normIncoming.startsWith("+") && normWhite.startsWith("+")
            if (bothExplicitInternational) {
                val ccIn = digitsIn.dropLast(10)
                val ccWhite = digitsWhite.dropLast(10)
                if (ccIn.isNotEmpty() && ccWhite.isNotEmpty() && ccIn != ccWhite) {
                    return false
                }
            }
            return digitsIn.takeLast(10) == digitsWhite.takeLast(10)
        }

        return digitsIn == digitsWhite
    }
}
