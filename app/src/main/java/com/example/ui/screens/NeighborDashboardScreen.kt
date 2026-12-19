package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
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
import com.example.model.VisitStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.PrimaryCareButton
import com.example.ui.components.SecondaryCareButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareCircleMonoStyle
import com.example.ui.theme.CareCircleThemeTokens

@Composable
fun NeighborDashboardScreen(
    uiState: CareCircleUiState,
    onToggleAvailability: () -> Unit,
    onSelectArrivalTime: (String) -> Unit,
    onAcceptVisit: () -> Unit,
    onCompleteVisit: () -> Unit,
    onDeclineVisit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = CareCircleThemeTokens.status
    val arrivalSlots = listOf("5:00 PM", "5:15 PM", "5:30 PM")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Title + availability pill
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Neighbor Visit Requests",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Mr. Rao's preferred visiting hours:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = uiState.preferredWindow,
                        style = CareCircleMonoStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                // Availability toggle chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Availability:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val availBg = if (uiState.sureshAvailableEvenings) status.successContainer else status.warningContainer
                    val availFg = if (uiState.sureshAvailableEvenings) status.onSuccessContainer else status.onWarningContainer
                    Surface(
                        shape = CircleShape,
                        color = availBg,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleAvailability)
                            .testTag("neighbor_availability_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (uiState.sureshAvailableEvenings) "Available Evenings (4–7 PM)" else "Unavailable Today",
                                style = MaterialTheme.typography.labelMedium,
                                color = availFg,
                            )
                        }
                    }
                }
            }
        }

        // Privacy Guard Notice
        item {
            NoticeBanner(
                text = "Privacy Guard active: You only see visit details explicitly shared by Mr. Rao. Private medical records and clinical notes are hidden.",
                icon = Icons.Rounded.Shield,
                tone = BadgeTone.Info,
            )
        }

        // Live action feedback banner
        item {
            AnimatedVisibility(visible = uiState.neighborBanner != null) {
                uiState.neighborBanner?.let { banner ->
                    NoticeBanner(
                        text = banner.message,
                        icon = if (banner.isError) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        tone = if (banner.isError) BadgeTone.Error else BadgeTone.Success,
                        modifier = Modifier.testTag("neighbor_status_banner"),
                    )
                }
            }
        }

        // Assigned Visit Request Card
        item {
            Text(
                text = "Assigned to You",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        item {
            val (badgeLabel, badgeTone, badgeIcon) = when (uiState.sureshVisitStatus) {
                VisitStatus.WAITING_ACCEPTANCE -> Triple("Waiting for acceptance", BadgeTone.Warning, Icons.Rounded.Schedule)
                VisitStatus.REMINDER_SENT -> Triple("Reminder sent", BadgeTone.Warning, Icons.Rounded.Schedule)
                VisitStatus.ACCEPTED -> Triple("Accepted by Suresh", BadgeTone.Success, Icons.Rounded.CheckCircle)
                VisitStatus.COMPLETED -> Triple("Visit completed", BadgeTone.Success, Icons.Rounded.CheckCircle)
                VisitStatus.DECLINED -> Triple("Reassignment required", BadgeTone.Error, Icons.Rounded.Warning)
            }
            CareCard {
                Text(
                    text = "Afternoon Home Visit & Tea — Mr. Rao",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Requested by Ananya Rao • Today at ${uiState.sureshExpectedTime}",
                    style = CareCircleMonoStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusBadge(label = badgeLabel, tone = badgeTone, icon = badgeIcon)
                Text(
                    text = "Drop by Apt 4B to check in on Mr. Rao and share evening tea. Please confirm whether you can attend so Ananya knows the visit is covered.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Arrival time selector pills
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Expected arrival time:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        arrivalSlots.forEach { slot ->
                            val selected = uiState.sureshExpectedTime == slot
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onSelectArrivalTime(slot) }
                                    .testTag("arrival_slot_${slot.replace(":", "").replace(" ", "_")}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = slot,
                                        style = CareCircleMonoStyle,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                // Action buttons
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryCareButton(
                        text = "Accept visit",
                        icon = Icons.Rounded.Check,
                        onClick = onAcceptVisit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("neighbor_accept_button"),
                    )
                    PrimaryCareButton(
                        text = "Mark visit completed",
                        icon = Icons.Rounded.TaskAlt,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        onClick = onCompleteVisit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("neighbor_complete_button"),
                    )
                    SecondaryCareButton(
                        text = "Decline / Cannot attend",
                        icon = Icons.Rounded.Close,
                        contentColor = MaterialTheme.colorScheme.error,
                        onClick = onDeclineVisit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("neighbor_decline_button"),
                    )
                }
            }
        }

        // Your Access Scope Card
        item {
            CareCard {
                Text(
                    text = "Your Access Scope",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AccessScopeRow("Assigned visit details", "Shared", isRestricted = false)
                AccessScopeRow("Preferred hours", if (uiState.sureshConsentShared) "Shared" else "Revoked", isRestricted = !uiState.sureshConsentShared)
                AccessScopeRow("Medical history", "Restricted", isRestricted = true)
                AccessScopeRow("Private family notes", "Restricted", isRestricted = true)
            }
        }
    }
}

@Composable
private fun AccessScopeRow(
    label: String,
    value: String,
    isRestricted: Boolean,
) {
    val bg = if (isRestricted) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val fg = if (isRestricted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
        }
    }
}
