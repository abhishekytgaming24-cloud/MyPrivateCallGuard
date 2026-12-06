package com.privateguard.callguard.data.contacts

import android.content.Context
import android.provider.ContactsContract
import com.privateguard.callguard.util.PhoneNumberMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsLoader(private val context: Context) {

    suspend fun loadPhoneContacts(): List<DeviceContact> = withContext(Dispatchers.IO) {
        val contacts = mutableListOf<DeviceContact>()
        val seenNumbers = HashSet<String>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} COLLATE NOCASE ASC"

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
            val numberIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val rawNumber = cursor.getString(numberIdx)?.trim().orEmpty()
                if (!PhoneNumberMatcher.isValidPhoneNumber(rawNumber)) continue

                val normalized = PhoneNumberMatcher.normalizeForStorage(rawNumber)
                val compKey = PhoneNumberMatcher.comparisonKey(rawNumber)
                val dedupKey = "$compKey|$normalized"

                if (seenNumbers.add(dedupKey)) {
                    val contactId = cursor.getString(idIdx).orEmpty()
                    val name = cursor.getString(nameIdx)?.trim().orEmpty()
                    contacts.add(
                        DeviceContact(
                            id = "${contactId}_$normalized",
                            name = name.ifBlank { rawNumber },
                            phoneNumber = rawNumber,
                            normalizedNumber = normalized,
                            comparisonKey = compKey
                        )
                    )
                }
            }
        }
        contacts
    }
}
