package com.privateguard.callguard.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.privateguard.callguard.CallGuardApplication
import com.privateguard.callguard.data.contacts.DeviceContact
import com.privateguard.callguard.data.local.BlockedCallEntry
import com.privateguard.callguard.data.local.WhitelistEntry
import com.privateguard.callguard.data.repository.SaveWhitelistResult
import com.privateguard.callguard.util.PhoneNumberMatcher
import com.privateguard.callguard.util.RoleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CallGuardUiState(
    val blockingEnabled: Boolean = true,
    val isRoleHeld: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val whitelist: List<WhitelistEntry> = emptyList(),
    val blockedCalls: List<BlockedCallEntry> = emptyList()
)

class CallGuardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as CallGuardApplication).repository

    private val _isRoleHeld = MutableStateFlow(RoleHelper.isCallScreeningRoleHeld(application))
    private val _hasContactsPermission = MutableStateFlow(RoleHelper.hasReadContactsPermission(application))

    private val _deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val deviceContacts: StateFlow<List<DeviceContact>> = _deviceContacts.asStateFlow()

    private val _isLoadingContacts = MutableStateFlow(false)
    val isLoadingContacts: StateFlow<Boolean> = _isLoadingContacts.asStateFlow()

    val uiState: StateFlow<CallGuardUiState> = combine(
        repository.blockingEnabledFlow,
        _isRoleHeld,
        _hasContactsPermission,
        repository.whitelistFlow,
        repository.blockedCallsFlow
    ) { blocking, roleHeld, contactsPerm, whitelist, blockedCalls ->
        CallGuardUiState(
            blockingEnabled = blocking,
            isRoleHeld = roleHeld,
            hasContactsPermission = contactsPerm,
            whitelist = whitelist,
            blockedCalls = blockedCalls
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CallGuardUiState(
            blockingEnabled = repository.isBlockingEnabled(),
            isRoleHeld = _isRoleHeld.value,
            hasContactsPermission = _hasContactsPermission.value
        )
    )

    fun refreshSystemStatus() {
        val app = getApplication<Application>()
        _isRoleHeld.value = RoleHelper.isCallScreeningRoleHeld(app)
        _hasContactsPermission.value = RoleHelper.hasReadContactsPermission(app)
    }

    fun setBlockingEnabled(enabled: Boolean) {
        repository.setBlockingEnabled(enabled)
    }

    fun addNumber(
        name: String,
        phoneNumber: String,
        onResult: (SaveWhitelistResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addWhitelistNumber(name, phoneNumber)
            onResult(result)
        }
    }

    fun updateNumber(
        original: WhitelistEntry,
        newName: String,
        newPhoneNumber: String,
        onResult: (SaveWhitelistResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.updateWhitelistEntry(original, newName, newPhoneNumber)
            onResult(result)
        }
    }

    fun deleteWhitelistEntry(entry: WhitelistEntry, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteWhitelistEntry(entry)
            onDone()
        }
    }

    fun loadDeviceContacts() {
        viewModelScope.launch {
            _isLoadingContacts.value = true
            try {
                _deviceContacts.value = repository.loadDeviceContacts()
            } finally {
                _isLoadingContacts.value = false
            }
        }
    }

    fun importSelectedContacts(selected: List<DeviceContact>, onImported: (Int) -> Unit) {
        viewModelScope.launch {
            val count = repository.importContacts(selected)
            onImported(count)
        }
    }

    fun clearBlockedHistory(onCleared: () -> Unit) {
        viewModelScope.launch {
            repository.clearBlockedHistory()
            onCleared()
        }
    }

    fun isContactAlreadyWhitelisted(contact: DeviceContact, whitelist: List<WhitelistEntry>): Boolean {
        return whitelist.any { PhoneNumberMatcher.isMatch(contact.phoneNumber, it.phoneNumber) }
    }
}
