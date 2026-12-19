package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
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
import com.example.model.CircleRole
import com.example.model.ConsentValue
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.NoticeBanner
import com.example.ui.theme.CareCircleMonoStyle
import com.example.ui.theme.CareCircleThemeTokens

@Composable
fun PrivacyConsentScreen(
    uiState: CareCircleUiState,
    onTogglePermission: (rowId: String, role: CircleRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Consent & Role-Based Access Control",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Permission changes take effect immediately across API endpoints, notifications, and the AI Privacy Guard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            NoticeBanner(
                text = "Tap any editable permission pill below to grant or revoke access immediately. Changes append to Mr. Rao's Consent Audit Log.",
                icon = Icons.Rounded.Shield,
                tone = BadgeTone.Info,
            )
        }

        // Mobile-friendly stacked RBAC cards (cleanly scannable with zero cramped horizontal table clipping!)
        items(uiState.consentRows, key = { it.id }) { row ->
            CareCard {
                Text(
                    text = row.category,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                PermissionRow(
                    roleLabel = "Family (Ananya)",
                    value = row.familyValue,
                    editable = row.familyEditable,
                    testTag = "perm_${row.id}_family",
                    onClick = { onTogglePermission(row.id, CircleRole.FAMILY) },
                )
                PermissionRow(
                    roleLabel = "Neighbor (Suresh)",
                    value = row.neighborValue,
                    editable = row.neighborEditable,
                    testTag = "perm_${row.id}_neighbor",
                    onClick = { onTogglePermission(row.id, CircleRole.NEIGHBOR) },
                )
                PermissionRow(
                    roleLabel = "Healthcare Pro (Dr. Mehta)",
                    value = row.doctorValue,
                    editable = row.doctorEditable,
                    testTag = "perm_${row.id}_doctor",
                    onClick = { onTogglePermission(row.id, CircleRole.DOCTOR) },
                )
            }
        }

        // Consent Audit Log
        item {
            CareCard {
                Text(
                    text = "Consent Audit Log",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.consentAuditLog.forEach { entry ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${entry.timestamp} • ${entry.message}",
                                style = CareCircleMonoStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    roleLabel: String,
    value: ConsentValue,
    editable: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val status = CareCircleThemeTokens.status
    val (bg, fg) = when {
        value == ConsentValue.ASSIGNED_ONLY -> MaterialTheme.colorScheme.surfaceContainerLow to MaterialTheme.colorScheme.primary
        value.isAllowed -> status.successContainer to status.onSuccessContainer
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = roleLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Surface(
            shape = CircleShape,
            color = bg,
            border = if (editable) {
                BorderStroke(1.dp, fg.copy(alpha = 0.35f))
            } else null,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .then(
                    if (editable) Modifier.clickable(onClick = onClick) else Modifier,
                )
                .testTag(testTag),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = value.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                )
            }
        }
    }
}
