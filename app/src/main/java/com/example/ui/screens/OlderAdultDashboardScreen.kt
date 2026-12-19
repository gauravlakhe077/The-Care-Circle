package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CareCircleUiState
import com.example.model.CareRoute
import com.example.model.CircleRole
import com.example.model.VisitStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.PrimaryCareButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareCircleThemeTokens

@Composable
fun OlderAdultDashboardScreen(
    uiState: CareCircleUiState,
    onConfirmSafe: () -> Unit,
    onRequestAssistance: () -> Unit,
    onConfirmArrival: () -> Unit,
    onToggleConsent: (CircleRole) -> Unit,
    onNavigate: (CareRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Warm accessible greeting header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Hello, Mr. Rao",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Saturday, Dec 19",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onNavigate(CareRoute.FamilyDashboard) }
                        .testTag("older_adult_family_link"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Family View",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Live status toast
        item {
            AnimatedVisibility(visible = uiState.mrRaoStatusToast != null) {
                uiState.mrRaoStatusToast?.let { msg ->
                    NoticeBanner(
                        text = msg,
                        icon = Icons.Rounded.CheckCircle,
                        tone = if (msg.contains("Assistance")) BadgeTone.Warning else BadgeTone.Success,
                        modifier = Modifier.testTag("mr_rao_toast"),
                    )
                }
            }
        }

        // Large Primary Safety Check-in Buttons (68.dp accessible targets!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PrimaryCareButton(
                    text = "I am safe & doing well",
                    icon = Icons.Rounded.CheckCircle,
                    minHeight = 68.dp,
                    onClick = onConfirmSafe,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mr_rao_safe_button"),
                )
                PrimaryCareButton(
                    text = "Request assistance",
                    icon = Icons.Rounded.SupportAgent,
                    minHeight = 68.dp,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    onClick = onRequestAssistance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mr_rao_help_button"),
                )
            }
        }

        // Today's Visitor Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Who is visiting today",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                CareCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Suresh (Neighbor)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Arriving at ${uiState.sureshExpectedTime}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        StatusBadge(
                            label = when (uiState.sureshVisitStatus) {
                                VisitStatus.ACCEPTED -> "Confirmed"
                                VisitStatus.COMPLETED -> "Completed"
                                VisitStatus.DECLINED -> "Declined"
                                else -> "Pending"
                            },
                            tone = when (uiState.sureshVisitStatus) {
                                VisitStatus.ACCEPTED, VisitStatus.COMPLETED -> BadgeTone.Success
                                VisitStatus.DECLINED -> BadgeTone.Error
                                else -> BadgeTone.Warning
                            },
                        )
                    }
                    Text(
                        text = "Evening tea & check-in within your preferred visiting hours.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrimaryCareButton(
                        text = "Confirm Suresh arrived",
                        icon = Icons.Rounded.DoorFront,
                        minHeight = 56.dp,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        onClick = onConfirmArrival,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_suresh_arrived_button"),
                    )
                }
            }
        }

        // Preferred Visiting Hours
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Preferred visiting hours",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = uiState.preferredWindow,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }

        // Simple Privacy & Consent Controls
        item {
            CareCard {
                Text(
                    text = "Who can see your info",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ConsentToggleRow(
                    name = "Ananya Rao (Daughter)",
                    scope = "Check-ins & medical history",
                    allowed = uiState.ananyaConsentAllowed,
                    allowedLabel = "Allowed",
                    testTag = "consent_toggle_ananya",
                    onClick = { onToggleConsent(CircleRole.FAMILY) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ConsentToggleRow(
                    name = "Suresh (Neighbor)",
                    scope = "Assigned visits only (No medical)",
                    allowed = uiState.sureshConsentShared,
                    allowedLabel = "Shared",
                    testTag = "consent_toggle_suresh",
                    onClick = { onToggleConsent(CircleRole.NEIGHBOR) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ConsentToggleRow(
                    name = "Dr. Mehta (Doctor)",
                    scope = "Escalations & authorized notes",
                    allowed = uiState.mehtaConsentAllowed,
                    allowedLabel = "Allowed",
                    testTag = "consent_toggle_mehta",
                    onClick = { onToggleConsent(CircleRole.DOCTOR) },
                )
            }
        }
    }
}

@Composable
private fun ConsentToggleRow(
    name: String,
    scope: String,
    allowed: Boolean,
    allowedLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val status = CareCircleThemeTokens.status
    val bg = if (allowed) status.successContainer else MaterialTheme.colorScheme.errorContainer
    val fg = if (allowed) status.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = scope,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = CircleShape,
            color = bg,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .testTag(testTag),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (allowed) allowedLabel else "Revoked",
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                )
            }
        }
    }
}
