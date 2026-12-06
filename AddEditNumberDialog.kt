package com.privateguard.callguard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.privateguard.callguard.R
import com.privateguard.callguard.data.local.WhitelistEntry
import com.privateguard.callguard.data.repository.SaveWhitelistResult
import com.privateguard.callguard.ui.theme.BorderSubtle
import com.privateguard.callguard.ui.theme.CoralDanger
import com.privateguard.callguard.ui.theme.EmeraldPrimary
import com.privateguard.callguard.ui.theme.ObsidianBg
import com.privateguard.callguard.ui.theme.SlateCard
import com.privateguard.callguard.ui.theme.SlateSurface
import com.privateguard.callguard.ui.theme.TextMuted
import com.privateguard.callguard.ui.theme.TextPrimary
import com.privateguard.callguard.ui.theme.TextSecondary

@Composable
fun AddEditNumberDialog(
    editingEntry: WhitelistEntry?,
    prefillPhone: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, onValidationResult: (SaveWhitelistResult) -> Unit) -> Unit
) {
    var name by remember(editingEntry) { mutableStateOf(editingEntry?.name.orEmpty()) }
    var phone by remember(editingEntry, prefillPhone) {
        mutableStateOf(editingEntry?.phoneNumber ?: prefillPhone)
    }
    var errorResId by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(
                    if (editingEntry == null) R.string.dialog_add_title else R.string.dialog_edit_title
                ),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text(stringResource(R.string.field_name_label)) },
                    placeholder = { Text(stringResource(R.string.field_name_hint), color = TextMuted) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        errorResId = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errorResId != null,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text(stringResource(R.string.field_phone_label)) },
                    placeholder = { Text(stringResource(R.string.field_phone_hint), color = TextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    supportingText = errorResId?.let { resId ->
                        {
                            Text(
                                text = stringResource(resId),
                                color = CoralDanger
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        errorBorderColor = CoralDanger,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, phone) { result ->
                        when (result) {
                            SaveWhitelistResult.Success -> onDismiss()
                            SaveWhitelistResult.InvalidNumber -> errorResId = R.string.error_invalid_phone
                            SaveWhitelistResult.DuplicateNumber -> errorResId = R.string.error_duplicate_phone
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel), color = TextSecondary)
            }
        }
    )
}
