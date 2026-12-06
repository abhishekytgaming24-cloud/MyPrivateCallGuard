package com.privateguard.callguard.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.privateguard.callguard.R
import com.privateguard.callguard.data.local.WhitelistEntry
import com.privateguard.callguard.data.repository.SaveWhitelistResult
import com.privateguard.callguard.ui.CallGuardViewModel
import com.privateguard.callguard.ui.components.AddEditNumberDialog
import com.privateguard.callguard.ui.components.ImportContactsSheet
import com.privateguard.callguard.ui.components.LanguageTogglePill
import com.privateguard.callguard.ui.theme.EmeraldContainer
import com.privateguard.callguard.ui.theme.EmeraldPrimary
import com.privateguard.callguard.ui.theme.ObsidianBg
import com.privateguard.callguard.ui.theme.SlateSurface
import com.privateguard.callguard.ui.theme.TextMuted
import com.privateguard.callguard.ui.theme.TextPrimary
import com.privateguard.callguard.ui.theme.TextSecondary
import com.privateguard.callguard.util.RoleHelper
import kotlinx.coroutines.launch

private enum class GuardTab {
    Dashboard, Whitelist, History
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallGuardApp(viewModel: CallGuardViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deviceContacts by viewModel.deviceContacts.collectAsStateWithLifecycle()
    val isLoadingContacts by viewModel.isLoadingContacts.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(GuardTab.Dashboard) }
    var showAddDialog by remember { mutableStateOf(false) }
    var prefillPhone by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<WhitelistEntry?>(null) }
    var showImportSheet by remember { mutableStateOf(false) }
    var showContactsSettingsDialog by remember { mutableStateOf(false) }

    var pendingImportOpenAfterPermission by remember { mutableStateOf(false) }

    val currentLang = remember(context) {
        val locales = AppCompatDelegate.getApplicationLocales()
        val tag = if (!locales.isEmpty) {
            locales[0]?.language
        } else {
            context.resources.configuration.locales[0]?.language
        }
        if (tag == "hi") "hi" else "en"
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.refreshSystemStatus()
        val granted = result.resultCode == Activity.RESULT_OK ||
            RoleHelper.isCallScreeningRoleHeld(context)
        scope.launch {
            snackbarHostState.showSnackbar(
                context.getString(
                    if (granted) R.string.msg_role_granted else R.string.msg_role_not_granted
                )
            )
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshSystemStatus()
        if (granted) {
            if (pendingImportOpenAfterPermission) {
                pendingImportOpenAfterPermission = false
                viewModel.loadDeviceContacts()
                showImportSheet = true
            }
        } else {
            pendingImportOpenAfterPermission = false
            showContactsSettingsDialog = true
        }
    }

    fun requestCallScreeningRole() {
        val intent = RoleHelper.createCallScreeningRoleIntent(context)
        if (intent != null) {
            roleLauncher.launch(intent)
        }
    }

    fun openContactImporter() {
        if (RoleHelper.hasReadContactsPermission(context)) {
            viewModel.loadDeviceContacts()
            showImportSheet = true
        } else {
            pendingImportOpenAfterPermission = true
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                },
                actions = {
                    LanguageTogglePill(
                        currentLang = currentLang,
                        onSelectLang = { lang ->
                            if (lang != currentLang) {
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(lang)
                                )
                            }
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                tonalElevation = 0.dp
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EmeraldPrimary,
                    selectedTextColor = EmeraldPrimary,
                    indicatorColor = EmeraldContainer,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )

                NavigationBarItem(
                    selected = currentTab == GuardTab.Dashboard,
                    onClick = { currentTab = GuardTab.Dashboard },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_dashboard)) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = currentTab == GuardTab.Whitelist,
                    onClick = { currentTab = GuardTab.Whitelist },
                    icon = { Icon(Icons.Rounded.Contacts, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_whitelist)) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = currentTab == GuardTab.History,
                    onClick = { currentTab = GuardTab.History },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_history)) },
                    colors = navColors
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                GuardTab.Dashboard -> DashboardScreen(
                    uiState = uiState,
                    onToggleBlocking = { enabled -> viewModel.setBlockingEnabled(enabled) },
                    onRequestRole = { requestCallScreeningRole() },
                    onRequestContactsPermission = {
                        pendingImportOpenAfterPermission = false
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onNavigateToWhitelist = { currentTab = GuardTab.Whitelist },
                    onNavigateToHistory = { currentTab = GuardTab.History }
                )

                GuardTab.Whitelist -> WhitelistScreen(
                    entries = uiState.whitelist,
                    onAddClick = {
                        prefillPhone = ""
                        editingEntry = null
                        showAddDialog = true
                    },
                    onImportContactsClick = { openContactImporter() },
                    onEditEntry = { entry ->
                        prefillPhone = ""
                        editingEntry = entry
                        showAddDialog = true
                    },
                    onDeleteEntry = { entry ->
                        viewModel.deleteWhitelistEntry(entry) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_number_removed)
                                )
                            }
                        }
                    }
                )

                GuardTab.History -> BlockedHistoryScreen(
                    blockedCalls = uiState.blockedCalls,
                    onAllowNumber = { phone ->
                        editingEntry = null
                        prefillPhone = phone
                        showAddDialog = true
                    },
                    onClearHistory = {
                        viewModel.clearBlockedHistory {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_history_cleared)
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddEditNumberDialog(
            editingEntry = editingEntry,
            prefillPhone = prefillPhone,
            onDismiss = {
                showAddDialog = false
                editingEntry = null
                prefillPhone = ""
            },
            onSave = { name, phone, onValidationResult ->
                val target = editingEntry
                if (target == null) {
                    viewModel.addNumber(name, phone) { result ->
                        onValidationResult(result)
                        if (result == SaveWhitelistResult.Success) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_number_added)
                                )
                            }
                        }
                    }
                } else {
                    viewModel.updateNumber(target, name, phone) { result ->
                        onValidationResult(result)
                        if (result == SaveWhitelistResult.Success) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_number_updated)
                                )
                            }
                        }
                    }
                }
            }
        )
    }

    if (showImportSheet) {
        ImportContactsSheet(
            contacts = deviceContacts,
            whitelist = uiState.whitelist,
            isLoading = isLoadingContacts,
            onDismiss = { showImportSheet = false },
            onImport = { selected ->
                viewModel.importSelectedContacts(selected) { count ->
                    showImportSheet = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.msg_contacts_imported, count)
                        )
                    }
                }
            }
        )
    }

    if (showContactsSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showContactsSettingsDialog = false },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = stringResource(R.string.contacts_permission_rationale_title),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.contacts_permission_rationale_msg),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showContactsSettingsDialog = false
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.open_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showContactsSettingsDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = TextSecondary)
                }
            }
        )
    }
}
