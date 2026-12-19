package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationImportant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CareCircleUiState
import com.example.model.CareRoute
import com.example.model.TaskStatus
import com.example.model.TimelineEvent
import com.example.model.TimelineTone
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
fun FamilyDashboardScreen(
    uiState: CareCircleUiState,
    onSetDemoStep: (Int) -> Unit,
    onNavigate: (CareRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = CareCircleThemeTokens.status
    val sureshTask = uiState.tasks.firstOrNull { it.id == "visit-suresh" }
    val morningTask = uiState.tasks.firstOrNull { it.id == "checkin-morning" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Heading + preferred window
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mr. Rao's Daily Care Status",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Preferred visiting hours:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = uiState.preferredWindow,
                        style = CareCircleMonoStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Interactive Demo Scenario Stepper (exact Stitch 1-4 flow)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Demo Scenario",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val steps = listOf(
                            1 to "1. Missed Check-ins",
                            2 to "2. AI Reminder",
                            3 to "3. Suresh Accepts",
                            4 to "4. Visit Completed",
                        )
                        steps.forEach { (stepNum, label) ->
                            val selected = uiState.demoStep == stepNum
                            val bg by animateColorAsState(
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                label = "stepper_bg",
                            )
                            val fg by animateColorAsState(
                                if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "stepper_fg",
                            )
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = bg,
                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onSetDemoStep(stepNum) }
                                    .testTag("demo_step_$stepNum"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = fg,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Escalation Banner matching demoStep
        item {
            val (bannerText, bannerTone, bannerIcon, actionLabel, actionStep) = when (uiState.demoStep) {
                2 -> BannerData(
                    "AI Follow-up Agent sent reminder to Suresh for the ${uiState.sureshExpectedTime} visit. Duplicate reminders blocked.",
                    BadgeTone.Warning,
                    Icons.Rounded.Schedule,
                    "Simulate Suresh Accept",
                    3,
                )
                3 -> BannerData(
                    "Suresh explicitly accepted the ${uiState.sureshExpectedTime} visit at 09:22 AM. Responsibility confirmed.",
                    BadgeTone.Info,
                    Icons.Rounded.CheckCircle,
                    "Mark Visit Completed",
                    4,
                )
                4 -> BannerData(
                    "Visit completed and confirmed by Suresh at 5:35 PM. Ananya Rao updated.",
                    BadgeTone.Success,
                    Icons.Rounded.CheckCircle,
                    null,
                    null,
                )
                else -> BannerData(
                    "${uiState.missedCheckIns} consecutive morning check-ins unanswered for Mr. Rao. Suresh has not yet accepted the ${uiState.sureshExpectedTime} visit.",
                    if (uiState.missedCheckIns > 0) BadgeTone.Error else BadgeTone.Success,
                    if (uiState.missedCheckIns > 0) Icons.Rounded.NotificationImportant else Icons.Rounded.CheckCircle,
                    if (uiState.missedCheckIns > 0) "Trigger AI Follow-up" else null,
                    2,
                )
            }
            NoticeBanner(
                text = bannerText,
                icon = bannerIcon,
                tone = bannerTone,
                actionLabel = actionLabel,
                onAction = actionStep?.let { step -> { onSetDemoStep(step) } },
                modifier = Modifier.testTag("family_escalation_banner"),
            )
        }

        // 2x2 KPI Summary Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        label = "Consecutive Missed Check-ins",
                        value = uiState.missedCheckIns.toString(),
                        valueColor = if (uiState.missedCheckIns > 0) MaterialTheme.colorScheme.error else status.success,
                        isHeadline = true,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = "Time Since Last Confirmation",
                        value = uiState.lastConfirmationLabel,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        isHeadline = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        label = "Current Responsible Person",
                        value = uiState.responsiblePerson,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        isHeadline = false,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = "Escalation Status",
                        value = uiState.escalationStatus,
                        valueColor = when {
                            uiState.escalationStatus.contains("Resolved") || uiState.escalationStatus.contains("Confirmed") -> status.success
                            uiState.escalationStatus.contains("Active") -> status.warning
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        isHeadline = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Today's Tasks & Visits Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Today's Tasks & Visits",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                PrimaryCareButton(
                    text = "Assign task",
                    icon = Icons.Rounded.AddTask,
                    onClick = { onNavigate(CareRoute.CareSchedule) },
                    modifier = Modifier.testTag("family_assign_task_button"),
                )
            }
        }

        // Primary Visit Card (Suresh)
        if (sureshTask != null) {
            item {
                val (badgeLabel, badgeTone, badgeIcon) = when (uiState.sureshVisitStatus) {
                    VisitStatus.WAITING_ACCEPTANCE -> Triple("Waiting for acceptance", BadgeTone.Warning, Icons.Rounded.Schedule)
                    VisitStatus.REMINDER_SENT -> Triple("Reminder sent", BadgeTone.Warning, Icons.Rounded.Schedule)
                    VisitStatus.ACCEPTED -> Triple("Accepted by Suresh", BadgeTone.Success, Icons.Rounded.CheckCircle)
                    VisitStatus.COMPLETED -> Triple("Visit completed", BadgeTone.Success, Icons.Rounded.CheckCircle)
                    VisitStatus.DECLINED -> Triple("Reassignment needed", BadgeTone.Error, Icons.Rounded.Warning)
                }
                CareCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = sureshTask.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${sureshTask.timeLabel} (Within ${uiState.preferredWindow})",
                                style = CareCircleMonoStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    StatusBadge(label = badgeLabel, tone = badgeTone, icon = badgeIcon)
                    Text(
                        text = sureshTask.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PrimaryCareButton(
                            text = "Simulate Accept",
                            onClick = { onSetDemoStep(3) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("simulate_suresh_accept_button"),
                        )
                        SecondaryCareButton(
                            text = "Mark Completed",
                            onClick = { onSetDemoStep(4) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mark_visit_completed_button"),
                        )
                    }
                }
            }
        }

        // Morning Check-in Card
        if (morningTask != null) {
            item {
                val isResolved = uiState.missedCheckIns == 0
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
                                text = "Morning Check-in",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = morningTask.timeLabel,
                                style = CareCircleMonoStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusBadge(
                            label = if (isResolved) "Confirmed" else "Missed",
                            tone = if (isResolved) BadgeTone.Success else BadgeTone.Error,
                            icon = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        )
                    }
                    Text(
                        text = if (isResolved) {
                            "Check-in status cleared following confirmation. Care circle updated."
                        } else {
                            morningTask.description
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Extra tasks added via Care Schedule
        val extraTasks = uiState.tasks.filter {
            it.id != "visit-suresh" && it.id != "checkin-morning" && it.id != "checkin-evening"
        }
        items(extraTasks.size) { index ->
            val task = extraTasks[index]
            CareCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium)
                        Text(task.timeLabel, style = CareCircleMonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(
                        label = when (task.status) {
                            TaskStatus.WAITING_ACCEPTANCE -> "Waiting"
                            TaskStatus.ACCEPTED -> "Accepted"
                            TaskStatus.COMPLETED -> "Done"
                            else -> "Scheduled"
                        },
                        tone = BadgeTone.Warning,
                    )
                }
            }
        }

        // LangGraph AI Care Coordinator State Card
        item {
            CareCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SmartToy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "AI Care Coordinator",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    StatusBadge(label = "LangGraph Active", tone = BadgeTone.Success, showDot = true)
                }

                val respState = when (uiState.demoStep) {
                    2 -> "Awaiting Reply" to status.warning
                    3 -> "Confirmed" to status.success
                    4 -> "Completed" to status.success
                    else -> "Pending Suresh" to status.warning
                }
                val followState = when (uiState.demoStep) {
                    2 -> "Sent (1/1)" to MaterialTheme.colorScheme.secondary
                    3 -> "Completed" to status.success
                    4 -> "Closed" to status.success
                    else -> "Ready" to MaterialTheme.colorScheme.secondary
                }
                val riskState = when (uiState.demoStep) {
                    2 -> "Monitoring" to status.warning
                    3 -> "Scheduled Cover" to status.success
                    4 -> "Resolved" to status.success
                    else -> "Escalated" to MaterialTheme.colorScheme.error
                }

                AgentRow("1. Schedule Monitor", "Verified", MaterialTheme.colorScheme.tertiary)
                AgentRow("2. Responsibility Agent", respState.first, respState.second)
                AgentRow("3. Follow-up Agent", followState.first, followState.second)
                AgentRow("4. Risk Escalation", riskState.first, riskState.second)
                AgentRow("5. Privacy Guard", "Medical Hidden", MaterialTheme.colorScheme.primary)
            }
        }

        // Care Activity Timeline
        item {
            CareCard {
                Text(
                    text = "Care Activity Timeline",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.timeline.take(6).forEach { event ->
                        TimelineItemRow(event = event)
                    }
                }
            }
        }
    }
}

private data class BannerData(
    val text: String,
    val tone: BadgeTone,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val actionLabel: String?,
    val actionStep: Int?,
)

@Composable
private fun KpiCard(
    label: String,
    value: String,
    valueColor: Color,
    isHeadline: Boolean,
    modifier: Modifier = Modifier,
) {
    CareCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = if (isHeadline) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
            color = valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AgentRow(
    title: String,
    statusLabel: String,
    statusColor: Color,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelMedium,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun TimelineItemRow(event: TimelineEvent) {
    val status = CareCircleThemeTokens.status
    val accent = when (event.tone) {
        TimelineTone.ERROR -> MaterialTheme.colorScheme.error
        TimelineTone.SECONDARY -> MaterialTheme.colorScheme.secondary
        TimelineTone.SUCCESS -> status.success
        TimelineTone.PRIMARY -> MaterialTheme.colorScheme.primary
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "${event.timestampLabel} • ${event.actor}",
                style = CareCircleMonoStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = event.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
