package com.privateguard.callguard.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.privateguard.callguard.R
import com.privateguard.callguard.ui.CallGuardUiState
import com.privateguard.callguard.ui.theme.AmberContainer
import com.privateguard.callguard.ui.theme.AmberWarning
import com.privateguard.callguard.ui.theme.BorderSubtle
import com.privateguard.callguard.ui.theme.CoralContainer
import com.privateguard.callguard.ui.theme.CoralDanger
import com.privateguard.callguard.ui.theme.EmeraldBright
import com.privateguard.callguard.ui.theme.EmeraldContainer
import com.privateguard.callguard.ui.theme.EmeraldPrimary
import com.privateguard.callguard.ui.theme.ObsidianBg
import com.privateguard.callguard.ui.theme.SkyAccent
import com.privateguard.callguard.ui.theme.SkyContainer
import com.privateguard.callguard.ui.theme.SlateCard
import com.privateguard.callguard.ui.theme.TextMuted
import com.privateguard.callguard.ui.theme.TextPrimary
import com.privateguard.callguard.ui.theme.TextSecondary
import com.privateguard.callguard.util.DateTimeFormatterUtil

@Composable
fun DashboardScreen(
    uiState: CallGuardUiState,
    onToggleBlocking: (Boolean) -> Unit,
    onRequestRole: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onNavigateToWhitelist: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val isProtected = uiState.blockingEnabled && uiState.isRoleHeld

    val heroBorderColor by animateColorAsState(
        targetValue = when {
            !uiState.isRoleHeld -> AmberWarning
            uiState.blockingEnabled -> EmeraldPrimary
            else -> BorderSubtle
        },
        label = "heroBorder"
    )

    val heroAccentColor by animateColorAsState(
        targetValue = when {
            !uiState.isRoleHeld -> AmberWarning
            uiState.blockingEnabled -> EmeraldPrimary
            else -> TextMuted
        },
        label = "heroAccent"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Privacy Pill Banner
        item {
            Surface(
                shape = RoundedCornerShape(50),
                color = SlateCard,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.privacy_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Main Protection Shield Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SlateCard,
                border = BorderStroke(1.5.dp, heroBorderColor.copy(alpha = 0.65f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    heroAccentColor.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(heroAccentColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isProtected) Icons.Rounded.Shield else Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = heroAccentColor,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = stringResource(
                                            when {
                                                !uiState.isRoleHeld -> R.string.status_needs_setup_title
                                                uiState.blockingEnabled -> R.string.status_active_title
                                                else -> R.string.status_paused_title
                                            }
                                        ),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.toggle_call_blocking),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroAccentColor
                                    )
                                }
                            }

                            Switch(
                                checked = uiState.blockingEnabled,
                                onCheckedChange = onToggleBlocking,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = EmeraldPrimary,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = SlateCard,
                                    uncheckedBorderColor = BorderSubtle
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(
                                when {
                                    !uiState.isRoleHeld -> R.string.status_needs_setup_subtitle
                                    uiState.blockingEnabled -> R.string.status_active_subtitle
                                    else -> R.string.status_paused_subtitle
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Empty whitelist warning banner when blocking is active
        if (uiState.blockingEnabled && uiState.whitelist.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberContainer,
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToWhitelist)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = AmberWarning
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.warning_empty_whitelist),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.stat_allowed_numbers),
                    value = uiState.whitelist.size.toString(),
                    accent = SkyAccent,
                    container = SkyContainer,
                    icon = Icons.Rounded.Contacts,
                    onClick = onNavigateToWhitelist,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.stat_blocked_total),
                    value = uiState.blockedCalls.size.toString(),
                    accent = CoralDanger,
                    container = CoralContainer,
                    icon = Icons.Rounded.Block,
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // System Readiness Checklist
        item {
            Text(
                text = stringResource(R.string.setup_checklist_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            ReadinessCard(
                title = stringResource(R.string.role_title),
                description = stringResource(
                    if (uiState.isRoleHeld) R.string.role_granted else R.string.role_missing
                ),
                granted = uiState.isRoleHeld,
                actionLabel = if (uiState.isRoleHeld) null else stringResource(R.string.role_button),
                onAction = onRequestRole
            )
        }

        item {
            ReadinessCard(
                title = stringResource(R.string.contacts_perm_title),
                description = stringResource(
                    if (uiState.hasContactsPermission) {
                        R.string.contacts_perm_granted
                    } else {
                        R.string.contacts_perm_missing
                    }
                ),
                granted = uiState.hasContactsPermission,
                actionLabel = if (uiState.hasContactsPermission) {
                    null
                } else {
                    stringResource(R.string.contacts_perm_button)
                },
                onAction = onRequestContactsPermission
            )
        }

        // Recent Blocked Calls Preview
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.recent_blocked_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (uiState.blockedCalls.isNotEmpty()) {
                    TextButton(onClick = onNavigateToHistory) {
                        Text(stringResource(R.string.view_all), color = SkyAccent)
                    }
                }
            }
        }

        if (uiState.blockedCalls.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = stringResource(R.string.no_recent_blocked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.blockedCalls.take(5), key = { it.id }) { call ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CoralContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = null,
                                tint = CoralDanger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = call.phoneNumber.ifBlank { stringResource(R.string.unknown_caller) },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = DateTimeFormatterUtil.formatTimestamp(context, call.timestamp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accent: Color,
    container: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ReadinessCard(
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(
            1.dp,
            if (granted) EmeraldPrimary.copy(alpha = 0.4f) else AmberWarning.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (granted) EmeraldContainer else AmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (granted) EmeraldBright else AmberWarning,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberWarning,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
