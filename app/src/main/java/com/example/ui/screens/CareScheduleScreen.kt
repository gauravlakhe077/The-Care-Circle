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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CareCircleUiState
import com.example.model.TaskStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.CareCard
import com.example.ui.components.PrimaryCareButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CareCircleMonoStyle

@Composable
fun CareScheduleScreen(
    uiState: CareCircleUiState,
    onCreateTask: (title: String, time: String, assignee: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val assignees = listOf(
        "Suresh (Neighbor)",
        "Ananya Rao (Family)",
        "Dr. Mehta (Caregiver)",
    )
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var preferredTime by rememberSaveable { mutableStateOf("4:30 PM") }
    var selectedAssignee by rememberSaveable { mutableStateOf(assignees.first()) }
    var showError by rememberSaveable { mutableStateOf(false) }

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
                    text = "Smart Care Scheduling",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Preferred visiting window:",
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

        item {
            Text(
                text = "Recurring & Today's Activities",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        items(uiState.tasks, key = { it.id }) { task ->
            val (badgeLabel, badgeTone) = when (task.status) {
                TaskStatus.MISSED -> "Missed" to BadgeTone.Error
                TaskStatus.WAITING_ACCEPTANCE -> "Waiting for acceptance" to BadgeTone.Warning
                TaskStatus.REMINDER_SENT -> "Reminder sent" to BadgeTone.Warning
                TaskStatus.ACCEPTED -> "Accepted" to BadgeTone.Success
                TaskStatus.COMPLETED -> "Completed" to BadgeTone.Success
                TaskStatus.DECLINED -> "Declined" to BadgeTone.Error
                TaskStatus.SCHEDULED -> "Scheduled" to BadgeTone.Neutral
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = task.timeLabel,
                            style = CareCircleMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusBadge(label = badgeLabel, tone = badgeTone)
                }
            }
        }

        // Schedule New Care Task Form
        item {
            CareCard {
                Text(
                    text = "Schedule New Care Task",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Task title",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = {
                            taskTitle = it
                            if (showError && it.isNotBlank()) showError = false
                        },
                        placeholder = { Text("e.g., Grocery & pharmacy drop-off") },
                        singleLine = true,
                        isError = showError,
                        supportingText = if (showError) {
                            { Text("Please enter a task title.") }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_task_title_input"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Preferred time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = preferredTime,
                        onValueChange = { preferredTime = it },
                        singleLine = true,
                        textStyle = CareCircleMonoStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_task_time_input"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Assign responsible person",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    assignees.forEach { option ->
                        val selected = selectedAssignee == option
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { selectedAssignee = option }
                                .testTag("assignee_option_${option.substringBefore(" ").lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                if (selected) {
                                    StatusBadge(label = "Selected", tone = BadgeTone.Info)
                                }
                            }
                        }
                    }
                }

                PrimaryCareButton(
                    text = "Create & request acceptance",
                    icon = Icons.Rounded.AddTask,
                    onClick = {
                        if (taskTitle.isBlank()) {
                            showError = true
                        } else {
                            onCreateTask(taskTitle, preferredTime, selectedAssignee)
                            taskTitle = ""
                            showError = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_create_task_button"),
                )
            }
        }
    }
}
