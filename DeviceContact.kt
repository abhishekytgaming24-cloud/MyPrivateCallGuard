package com.privateguard.callguard.data.contacts

data class DeviceContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val normalizedNumber: String,
    val comparisonKey: String
)
