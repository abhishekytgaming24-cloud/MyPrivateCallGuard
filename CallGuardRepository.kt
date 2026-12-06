package com.privateguard.callguard.data.repository

import com.privateguard.callguard.data.contacts.ContactsLoader
import com.privateguard.callguard.data.contacts.DeviceContact
import com.privateguard.callguard.data.local.BlockedCallDao
import com.privateguard.callguard.data.local.BlockedCallEntry
import com.privateguard.callguard.data.local.GuardPreferences
import com.privateguard.callguard.data.local.WhitelistDao
import com.privateguard.callguard.data.local.WhitelistEntry
import com.privateguard.callguard.util.PhoneNumberMatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface SaveWhitelistResult {
    data object Success : SaveWhitelistResult
    data object InvalidNumber : SaveWhitelistResult
    data object DuplicateNumber : SaveWhitelistResult
}

class CallGuardRepository(
    private val whitelistDao: WhitelistDao,
    private val blockedCallDao: BlockedCallDao,
    private val preferences: GuardPreferences,
    private val contactsLoader: ContactsLoader
) {
    val whitelistFlow: Flow<List<WhitelistEntry>> = whitelistDao.observeAll()
    val blockedCallsFlow: Flow<List<BlockedCallEntry>> = blockedCallDao.observeAll()
    val blockingEnabledFlow: StateFlow<Boolean> = preferences.blockingEnabled

    fun setBlockingEnabled(enabled: Boolean) {
        preferences.setBlockingEnabled(enabled)
    }

    fun isBlockingEnabled(): Boolean = preferences.isBlockingEnabled()

    suspend fun addWhitelistNumber(name: String, rawNumber: String): SaveWhitelistResult {
        if (!PhoneNumberMatcher.isValidPhoneNumber(rawNumber)) {
            return SaveWhitelistResult.InvalidNumber
        }
        val normalized = PhoneNumberMatcher.normalizeForStorage(rawNumber)
        val key = PhoneNumberMatcher.comparisonKey(rawNumber)

        val existing = whitelistDao.getAllSync()
        if (existing.any { PhoneNumberMatcher.isMatch(rawNumber, it.phoneNumber) }) {
            return SaveWhitelistResult.DuplicateNumber
        }

        val entry = WhitelistEntry(
            name = name.trim(),
            phoneNumber = rawNumber.trim(),
            normalizedNumber = normalized,
            comparisonKey = key
        )
        val rowId = whitelistDao.insert(entry)
        return if (rowId == -1L) SaveWhitelistResult.DuplicateNumber else SaveWhitelistResult.Success
    }

    suspend fun updateWhitelistEntry(
        original: WhitelistEntry,
        newName: String,
        newRawNumber: String
    ): SaveWhitelistResult {
        if (!PhoneNumberMatcher.isValidPhoneNumber(newRawNumber)) {
            return SaveWhitelistResult.InvalidNumber
        }
        val normalized = PhoneNumberMatcher.normalizeForStorage(newRawNumber)
        val key = PhoneNumberMatcher.comparisonKey(newRawNumber)

        val others = whitelistDao.getAllSync().filter { it.id != original.id }
        if (others.any { PhoneNumberMatcher.isMatch(newRawNumber, it.phoneNumber) }) {
            return SaveWhitelistResult.DuplicateNumber
        }

        whitelistDao.update(
            original.copy(
                name = newName.trim(),
                phoneNumber = newRawNumber.trim(),
                normalizedNumber = normalized,
                comparisonKey = key
            )
        )
        return SaveWhitelistResult.Success
    }

    suspend fun deleteWhitelistEntry(entry: WhitelistEntry) {
        whitelistDao.delete(entry)
    }

    suspend fun importContacts(contacts: List<DeviceContact>): Int {
        if (contacts.isEmpty()) return 0
        val existing = whitelistDao.getAllSync()
        val toInsert = mutableListOf<WhitelistEntry>()

        for (contact in contacts) {
            val alreadyPresent = existing.any {
                PhoneNumberMatcher.isMatch(contact.phoneNumber, it.phoneNumber)
            } || toInsert.any {
                PhoneNumberMatcher.isMatch(contact.phoneNumber, it.phoneNumber)
            }

            if (!alreadyPresent) {
                toInsert.add(
                    WhitelistEntry(
                        name = contact.name.trim(),
                        phoneNumber = contact.phoneNumber.trim(),
                        normalizedNumber = contact.normalizedNumber,
                        comparisonKey = contact.comparisonKey
                    )
                )
            }
        }

        if (toInsert.isEmpty()) return 0
        val insertedIds = whitelistDao.insertAll(toInsert)
        return insertedIds.count { it != -1L }
    }

    suspend fun loadDeviceContacts(): List<DeviceContact> {
        return contactsLoader.loadPhoneContacts()
    }

    suspend fun isNumberWhitelisted(rawNumber: String): Boolean {
        if (rawNumber.isBlank()) return false
        val normalized = PhoneNumberMatcher.normalizeForStorage(rawNumber)
        val key = PhoneNumberMatcher.comparisonKey(rawNumber)

        // Fast indexed SQLite lookup first
        val candidates = whitelistDao.findCandidates(key, normalized)
        if (candidates.any { PhoneNumberMatcher.isMatch(rawNumber, it.phoneNumber) }) {
            return true
        }

        // Fallback full check for unusual carrier/trunk formats
        val all = whitelistDao.getAllSync()
        return all.any { PhoneNumberMatcher.isMatch(rawNumber, it.phoneNumber) }
    }

    suspend fun logBlockedCall(rawNumber: String) {
        blockedCallDao.insert(
            BlockedCallEntry(
                phoneNumber = rawNumber.trim(),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearBlockedHistory() {
        blockedCallDao.clearAll()
    }
}
