package com.privateguard.callguard

import android.app.Application
import com.privateguard.callguard.data.contacts.ContactsLoader
import com.privateguard.callguard.data.local.CallGuardDatabase
import com.privateguard.callguard.data.local.GuardPreferences
import com.privateguard.callguard.data.repository.CallGuardRepository

class CallGuardApplication : Application() {

    val database: CallGuardDatabase by lazy {
        CallGuardDatabase.getInstance(this)
    }

    val preferences: GuardPreferences by lazy {
        GuardPreferences(this)
    }

    val repository: CallGuardRepository by lazy {
        CallGuardRepository(
            whitelistDao = database.whitelistDao(),
            blockedCallDao = database.blockedCallDao(),
            preferences = preferences,
            contactsLoader = ContactsLoader(this)
        )
    }
}
