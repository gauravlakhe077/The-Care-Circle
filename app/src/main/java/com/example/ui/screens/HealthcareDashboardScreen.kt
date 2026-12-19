package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CareCircleUiState
import com.example.model.TimelineTone
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.PrimaryCareButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareCircleMonoStyle
import com.example.ui.theme.CareCircleThemeTokens

@Composable
fun HealthcareDashboardScreen(
    uiState: CareCircleUiState,
    onMarkConcernReviewed: () -> Unit,
    onAddFollowUpNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = CareCircleThemeTokens.status
    var noteDraft by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header + consent authorized badge
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Authorized Caregiver & Escalation Review",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "CareCircle coordinates follow-ups only; clinical decisions remain with qualified professionals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusBadge(
                    label = if (uiState.mehtaConsentAllowed) "Consent Authorized" else "Consent Revoked",
                    tone = if (uiState.mehtaConsentAllowed) BadgeTone.Success else BadgeTone.Error,
                    icon = Icons.Rounded.VerifiedUser,
                )
            }
        }

        // Escalated Concern Card
        item {
            val borderColor = if (uiState.concernReviewedByDoctor) {
                status.success.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            }
            CareCard(borderColor = borderColor) {
                Text(
                    text = "Escalated Concern: Mr. Rao (${uiState.missedCheckIns} Consecutive Missed Check-ins)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Escalated at 09:00 AM • Triggered by Risk Escalation Agent",
                    style = CareCircleMonoStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusBadge(
                    label = if (uiState.concernReviewedByDoctor) "Reviewed by Dr. Mehta" else "Unreviewed",
                    tone = if (uiState.concernReviewedByDoctor) BadgeTone.Success else BadgeTone.Error,
                    icon = if (uiState.concernReviewedByDoctor) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                )
                Text(
                    text = "Morning check-ins at 8:00 AM yesterday and 8:30 AM today received no response. Daughter Ananya Rao is travelling; neighbor Suresh is assigned for a ${uiState.sureshExpectedTime} visit.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                PrimaryCareButton(
                    text = if (uiState.concernReviewedByDoctor) "Concern reviewed" else "Mark concern as reviewed",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = onMarkConcernReviewed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_mark_reviewed_button"),
                )
            }
        }

        // Authorized Check-in & Visit History
        item {
            CareCard {
                Text(
                    text = "Authorized Check-in & Visit History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.checkInHistory.forEachIndexed { idx, row ->
                        val statusColor = when (row.tone) {
                            TimelineTone.ERROR -> MaterialTheme.colorScheme.error
                            TimelineTone.SUCCESS -> status.success
                            TimelineTone.SECONDARY -> status.warning
                            TimelineTone.PRIMARY -> MaterialTheme.colorScheme.primary
                        }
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
                                    .padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = row.activity,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${row.time} • ${row.responsible}",
                                    style = CareCircleMonoStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = row.statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                            )
                        }
                        if (idx < uiState.checkInHistory.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        // Authorized Professional Notes
        item {
            CareCard {
                Text(
                    text = "Follow-up Notes (Authorized)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.followUpNotes.forEach { note ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${note.timestamp} • ${note.author}",
                                    style = CareCircleMonoStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = note.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                Text(
                    text = "Record follow-up action",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Add coordination follow-up note...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_note_input"),
                )
                PrimaryCareButton(
                    text = "Save follow-up note",
                    onClick = {
                        if (noteDraft.isNotBlank()) {
                            onAddFollowUpNote(noteDraft)
                            noteDraft = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_save_note_button"),
                )
            }
        }
    }
}
