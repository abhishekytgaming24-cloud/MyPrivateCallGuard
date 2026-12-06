package com.privateguard.callguard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.privateguard.callguard.R
import com.privateguard.callguard.data.contacts.DeviceContact
import com.privateguard.callguard.data.local.WhitelistEntry
import com.privateguard.callguard.ui.theme.BorderSubtle
import com.privateguard.callguard.ui.theme.EmeraldBright
import com.privateguard.callguard.ui.theme.EmeraldContainer
import com.privateguard.callguard.ui.theme.EmeraldPrimary
import com.privateguard.callguard.ui.theme.ObsidianBg
import com.privateguard.callguard.ui.theme.SkyAccent
import com.privateguard.callguard.ui.theme.SlateCard
import com.privateguard.callguard.ui.theme.SlateSurface
import com.privateguard.callguard.ui.theme.TextMuted
import com.privateguard.callguard.ui.theme.TextPrimary
import com.privateguard.callguard.ui.theme.TextSecondary
import com.privateguard.callguard.util.PhoneNumberMatcher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportContactsSheet(
    contacts: List<DeviceContact>,
    whitelist: List<WhitelistEntry>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onImport: (List<DeviceContact>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) contacts
        else {
            val q = searchQuery.trim().lowercase()
            contacts.filter {
                it.name.lowercase().contains(q) || it.phoneNumber.lowercase().contains(q)
            }
        }
    }

    val alreadyWhitelistedIds = remember(contacts, whitelist) {
        contacts.filter { contact ->
            whitelist.any { PhoneNumberMatcher.isMatch(contact.phoneNumber, it.phoneNumber) }
        }.map { it.id }.toSet()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.import_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.btn_cancel),
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.search_contacts_hint)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val selectableContacts = remember(filteredContacts, alreadyWhitelistedIds) {
                filteredContacts.filterNot { it.id in alreadyWhitelistedIds }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = selectableContacts.isNotEmpty(),
                        onClick = {
                            selectedIds = selectedIds + selectableContacts.map { it.id }
                        }
                    ) {
                        Text(stringResource(R.string.select_all), color = SkyAccent)
                    }
                    TextButton(
                        enabled = selectedIds.isNotEmpty(),
                        onClick = { selectedIds = emptySet() }
                    ) {
                        Text(stringResource(R.string.clear_selection), color = TextSecondary)
                    }
                }

                Button(
                    enabled = selectedIds.isNotEmpty(),
                    onClick = {
                        val chosen = contacts.filter { it.id in selectedIds }
                        onImport(chosen)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.import_selected_count, selectedIds.size))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.loading_contacts),
                                color = TextSecondary
                            )
                        }
                    }
                }

                filteredContacts.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Rounded.Contacts,
                        title = stringResource(R.string.no_contacts_found),
                        subtitle = if (searchQuery.isNotBlank()) {
                            stringResource(R.string.no_search_results)
                        } else {
                            ""
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredContacts, key = { it.id }) { contact ->
                            val isAlreadyAllowed = contact.id in alreadyWhitelistedIds
                            val isSelected = contact.id in selectedIds

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isAlreadyAllowed) {
                                        selectedIds = if (isSelected) {
                                            selectedIds - contact.id
                                        } else {
                                            selectedIds + contact.id
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = SlateCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) EmeraldPrimary else BorderSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isAlreadyAllowed) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(22.dp)
                                        )
                                    } else {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedIds = if (checked) {
                                                    selectedIds + contact.id
                                                } else {
                                                    selectedIds - contact.id
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = EmeraldPrimary,
                                                checkmarkColor = ObsidianBg,
                                                uncheckedColor = TextMuted
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = contact.phoneNumber,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (isAlreadyAllowed) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = EmeraldContainer
                                        ) {
                                            Text(
                                                text = stringResource(R.string.already_allowed),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldBright,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
