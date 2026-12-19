package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Elderly
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.NotificationImportant
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CareCircleUiState
import com.example.model.CareRoute
import com.example.model.VisitStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.CareCircleBrandMark
import com.example.ui.components.PrimaryCareButton
import com.example.ui.components.SecondaryCareButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareCircleMonoStyle
import com.example.ui.theme.CareCircleThemeTokens

@Composable
fun LandingScreen(
    uiState: CareCircleUiState,
    onNavigate: (CareRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = CareCircleThemeTokens.status

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        // Sticky-style clean header
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CareCircleBrandMark(size = 38.dp)
                        SecondaryCareButton(
                            text = "Sign in",
                            onClick = { onNavigate(CareRoute.FamilyDashboard) },
                            modifier = Modifier.testTag("landing_sign_in_button"),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }

        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    StatusBadge(
                        label = "Agentic AI Care Coordination",
                        tone = BadgeTone.Info,
                        showDot = true,
                    )

                    Text(
                        text = "No care commitment forgotten, ignored, or assumed.",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = "CareCircle connects older adults living independently with their family, trusted neighbors, and healthcare professionals—tracking daily check-ins, enforcing explicit task acceptance, and escalating unresolved concerns automatically.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Generated calm Scandinavian hero artwork
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_carecircle_hero_v2_1797672112360),
                            contentDescription = "Sunlit home surrounded by serene CareCircle rings",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        PrimaryCareButton(
                            text = "Explore Mr. Rao Live Demo",
                            icon = Icons.Rounded.PlayCircle,
                            onClick = { onNavigate(CareRoute.FamilyDashboard) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("launch_demo_button"),
                        )
                        SecondaryCareButton(
                            text = "Open Older Adult View",
                            icon = Icons.Rounded.Elderly,
                            onClick = { onNavigate(CareRoute.OlderAdultDashboard) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_older_adult_button"),
                        )
                    }

                    // Live Scenario Preview Card (exact mirror of Stitch hero card)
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
                                    text = "Mr. Rao's Care Circle",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Preferred visits: ${uiState.preferredWindow}",
                                    style = CareCircleMonoStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StatusBadge(
                                label = if (uiState.missedCheckIns > 0) "AI Monitoring" else "All Clear",
                                tone = if (uiState.missedCheckIns > 0) BadgeTone.Warning else BadgeTone.Success,
                                icon = if (uiState.missedCheckIns > 0) Icons.Rounded.Schedule else Icons.Rounded.CheckCircle,
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        if (uiState.missedCheckIns > 0) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.68f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationImportant,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(20.dp),
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${uiState.missedCheckIns} Morning Check-ins Unanswered",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                        Text(
                                            text = "AI Agent checked schedule & escalated to Ananya Rao.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${uiState.sureshExpectedTime} Neighbor Visit",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Assigned to Suresh • ${
                                            when (uiState.sureshVisitStatus) {
                                                VisitStatus.ACCEPTED -> "Confirmed"
                                                VisitStatus.COMPLETED -> "Completed"
                                                VisitStatus.DECLINED -> "Needs reassignment"
                                                VisitStatus.REMINDER_SENT -> "Reminder sent"
                                                VisitStatus.WAITING_ACCEPTANCE -> "Awaiting reply"
                                            }
                                        }",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StatusBadge(
                                    label = when (uiState.sureshVisitStatus) {
                                        VisitStatus.ACCEPTED -> "Accepted"
                                        VisitStatus.COMPLETED -> "Done"
                                        VisitStatus.DECLINED -> "Declined"
                                        else -> "Pending"
                                    },
                                    tone = when (uiState.sureshVisitStatus) {
                                        VisitStatus.ACCEPTED, VisitStatus.COMPLETED -> BadgeTone.Success
                                        VisitStatus.DECLINED -> BadgeTone.Error
                                        else -> BadgeTone.Warning
                                    },
                                    icon = Icons.Rounded.CheckCircle,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Medical history protected from neighbors",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Protected by consent guard",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        }

        // How It Works
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "How CareCircle coordinates every day",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "A structured, state-based agent workflow verifies commitments and protects privacy at every step.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FeatureCard(
                    icon = Icons.Outlined.CalendarMonth,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Schedule & Explicit Acceptance",
                    body = "Tasks never show as confirmed until the assigned neighbor or caregiver explicitly taps Accept.",
                )
                FeatureCard(
                    icon = Icons.Outlined.SmartToy,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = "Agentic AI Follow-Up",
                    body = "If a check-in is missed or a visit goes unconfirmed, the AI Coordinator checks context, sends reminders, and prevents duplicates.",
                )
                FeatureCard(
                    icon = Icons.Outlined.Shield,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    title = "Consent-Guarded Escalation",
                    body = "Repeated missed check-ins escalate to authorized family or clinicians while keeping medical records hidden from neighbors.",
                )
            }
        }

        // Role-Based Benefits
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Tailored dashboards for every role",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Each participant sees only what they need—with strict role-based access control enforced immediately.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    RolePreviewCard(
                        icon = Icons.Outlined.Elderly,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Older Adult",
                        description = "Large buttons, high contrast, preferred visiting hours, and one-tap \"I am safe\" or consent controls.",
                        cta = "Preview Mr. Rao's view",
                        testTag = "role_card_older_adult",
                        onClick = { onNavigate(CareRoute.OlderAdultDashboard) },
                    )
                    RolePreviewCard(
                        icon = Icons.Outlined.FamilyRestroom,
                        tint = MaterialTheme.colorScheme.secondary,
                        title = "Family Member",
                        description = "Real-time care status, missed check-in alerts, responsibility tracking, and full activity timeline.",
                        cta = "Preview Ananya's view",
                        testTag = "role_card_family",
                        onClick = { onNavigate(CareRoute.FamilyDashboard) },
                    )
                    RolePreviewCard(
                        icon = Icons.Outlined.VolunteerActivism,
                        tint = MaterialTheme.colorScheme.tertiary,
                        title = "Neighbor / Volunteer",
                        description = "Accept or decline visit requests, confirm arrival, and view only shared visit details—never medical history.",
                        cta = "Preview Suresh's view",
                        testTag = "role_card_neighbor",
                        onClick = { onNavigate(CareRoute.NeighborDashboard) },
                    )
                    RolePreviewCard(
                        icon = Icons.Outlined.MedicalServices,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Healthcare Pro",
                        description = "Review escalated coordination concerns, check-in history, and record authorized follow-up notes.",
                        cta = "Preview Dr. Mehta's view",
                        testTag = "role_card_doctor",
                        onClick = { onNavigate(CareRoute.HealthcareDashboard) },
                    )
                }
            }
        }

        // Privacy-First Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CareCard(contentPadding = PaddingValues(22.dp)) {
                    Text(
                        text = "Privacy-first by architecture, not just UI",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Mr. Rao controls explicit, revocable consent for every person in his circle. CareCircle never diagnoses or makes clinical decisions, and never exposes private medical history in neighbor views.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrivacySummaryRow(
                        label = "Medical history → Neighbor",
                        badge = "Blocked by default",
                        color = MaterialTheme.colorScheme.error,
                    )
                    PrivacySummaryRow(
                        label = "Visit schedule → Neighbor",
                        badge = "Assigned tasks only",
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    PrivacySummaryRow(
                        label = "Consent revocation",
                        badge = "Immediate effect",
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SecondaryCareButton(
                        text = "Open Privacy & Consent Matrix",
                        icon = Icons.Outlined.Shield,
                        onClick = { onNavigate(CareRoute.PrivacyConsent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_privacy_matrix_button"),
                    )
                }

                // Footer
                Text(
                    text = "CareCircle — Independent Living Care Coordination Platform\nNon-diagnostic coordination tool • Clinical decisions remain with qualified professionals",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    body: String,
) {
    CareCard {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RolePreviewCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String,
    cta: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = cta,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PrivacySummaryRow(
    label: String,
    badge: String,
    color: Color,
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
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                color = color,
            )
        }
    }
}
