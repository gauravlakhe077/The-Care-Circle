package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.BannerNotice
import com.example.model.CareCircleUiState
import com.example.model.CareRoute
import com.example.model.CareTask
import com.example.model.CheckInHistoryRow
import com.example.model.CircleRole
import com.example.model.ConsentAuditEntry
import com.example.model.ConsentMatrixRow
import com.example.model.ConsentValue
import com.example.model.FollowUpNote
import com.example.model.TaskKind
import com.example.model.TaskStatus
import com.example.model.TimelineEvent
import com.example.model.TimelineTone
import com.example.model.VisitStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CareCircleViewModel : ViewModel() {

    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<CareCircleUiState> = _uiState.asStateFlow()

    fun navigateTo(route: CareRoute) {
        _uiState.update { state ->
            if (state.currentRoute == route) {
                state
            } else {
                state.copy(
                    currentRoute = route,
                    backStack = state.backStack + state.currentRoute,
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.backStack.isEmpty()) {
            if (current.currentRoute != CareRoute.Landing) {
                _uiState.update { it.copy(currentRoute = CareRoute.Landing) }
                return true
            }
            return false
        }
        _uiState.update { state ->
            state.copy(
                currentRoute = state.backStack.last(),
                backStack = state.backStack.dropLast(1),
            )
        }
        return true
    }

    fun setDemoStep(step: Int) {
        _uiState.update { state ->
            when (step) {
                1 -> state.copy(
                    demoStep = 1,
                    missedCheckIns = 2,
                    lastConfirmationLabel = "14h 20m",
                    escalationStatus = "Active — Family Notified",
                    sureshVisitStatus = VisitStatus.WAITING_ACCEPTANCE,
                    unreadNotifications = 2,
                    tasks = state.tasks.map { task ->
                        if (task.id == "visit-suresh") {
                            task.copy(
                                status = TaskStatus.WAITING_ACCEPTANCE,
                                description = "Assigned to Suresh (Neighbor). Task is never marked confirmed until Suresh explicitly accepts. Medical history remains hidden.",
                            )
                        } else task
                    },
                    timeline = listOf(
                        TimelineEvent(
                            id = "tl-1",
                            timestampLabel = "09:00 AM",
                            actor = "Risk Escalation Agent",
                            message = "2nd morning check-in unanswered. Notified Ananya Rao.",
                            tone = TimelineTone.ERROR,
                        ),
                        TimelineEvent(
                            id = "tl-2",
                            timestampLabel = "08:45 AM",
                            actor = "Ananya Rao",
                            message = "Assigned 5:00 PM home visit to Suresh (Neighbor).",
                            tone = TimelineTone.SECONDARY,
                        ),
                    ),
                )

                2 -> state.copy(
                    demoStep = 2,
                    missedCheckIns = 2,
                    lastConfirmationLabel = "14h 20m",
                    escalationStatus = "Follow-up Sent",
                    sureshVisitStatus = VisitStatus.REMINDER_SENT,
                    unreadNotifications = 2,
                    tasks = state.tasks.map { task ->
                        if (task.id == "visit-suresh") {
                            task.copy(
                                status = TaskStatus.REMINDER_SENT,
                                description = "AI Follow-up Agent sent reminder to Suresh for the ${state.sureshExpectedTime} visit. Duplicate reminders blocked.",
                            )
                        } else task
                    },
                    timeline = listOf(
                        TimelineEvent(
                            id = "tl-step2",
                            timestampLabel = "09:15 AM",
                            actor = "Follow-up Agent",
                            message = "Sent visit acceptance reminder to Suresh.",
                            tone = TimelineTone.SECONDARY,
                        ),
                        TimelineEvent(
                            id = "tl-1",
                            timestampLabel = "09:00 AM",
                            actor = "Risk Escalation Agent",
                            message = "2nd morning check-in unanswered. Notified Ananya Rao.",
                            tone = TimelineTone.ERROR,
                        ),
                    ),
                )

                3 -> state.copy(
                    demoStep = 3,
                    missedCheckIns = 2,
                    lastConfirmationLabel = "14h 20m",
                    escalationStatus = "Visit Confirmed",
                    sureshVisitStatus = VisitStatus.ACCEPTED,
                    unreadNotifications = 1,
                    tasks = state.tasks.map { task ->
                        if (task.id == "visit-suresh") {
                            task.copy(
                                status = TaskStatus.ACCEPTED,
                                description = "Confirmed by Suresh at 09:22 AM. Expected arrival: ${state.sureshExpectedTime}. Medical history remains protected.",
                            )
                        } else task
                    },
                    checkInHistory = state.checkInHistory.map { row ->
                        if (row.id == "hist-visit") {
                            row.copy(statusLabel = "Accepted", tone = TimelineTone.SUCCESS)
                        } else row
                    },
                    timeline = listOf(
                        TimelineEvent(
                            id = "tl-step3",
                            timestampLabel = "09:22 AM",
                            actor = "Suresh (Neighbor)",
                            message = "Explicitly accepted ${state.sureshExpectedTime} visit request.",
                            tone = TimelineTone.SUCCESS,
                        ),
                        TimelineEvent(
                            id = "tl-step2",
                            timestampLabel = "09:15 AM",
                            actor = "Follow-up Agent",
                            message = "Sent visit acceptance reminder to Suresh.",
                            tone = TimelineTone.SECONDARY,
                        ),
                    ),
                )

                4 -> state.copy(
                    demoStep = 4,
                    missedCheckIns = 0,
                    lastConfirmationLabel = "Just now",
                    escalationStatus = "Resolved",
                    sureshVisitStatus = VisitStatus.COMPLETED,
                    unreadNotifications = 0,
                    tasks = state.tasks.map { task ->
                        if (task.id == "visit-suresh") {
                            task.copy(
                                status = TaskStatus.COMPLETED,
                                description = "Suresh confirmed visit completion at 5:35 PM. Mr. Rao is doing well.",
                            )
                        } else task
                    },
                    checkInHistory = state.checkInHistory.map { row ->
                        if (row.id == "hist-visit") {
                            row.copy(statusLabel = "Completed", tone = TimelineTone.SUCCESS)
                        } else row
                    },
                    timeline = listOf(
                        TimelineEvent(
                            id = "tl-step4",
                            timestampLabel = "05:35 PM",
                            actor = "Suresh (Neighbor)",
                            message = "Marked ${state.sureshExpectedTime} visit completed. Status updated for Ananya.",
                            tone = TimelineTone.SUCCESS,
                        ),
                        TimelineEvent(
                            id = "tl-step3",
                            timestampLabel = "09:22 AM",
                            actor = "Suresh (Neighbor)",
                            message = "Explicitly accepted ${state.sureshExpectedTime} visit request.",
                            tone = TimelineTone.SUCCESS,
                        ),
                    ),
                )

                else -> state
            }
        }
    }

    // Older Adult Dashboard actions
    fun confirmMrRaoSafe() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                missedCheckIns = 0,
                lastConfirmationLabel = "Just now",
                escalationStatus = if (state.sureshVisitStatus == VisitStatus.COMPLETED) "Resolved" else "Confirmed Safe",
                unreadNotifications = 0,
                mrRaoStatusToast = "Thank you, Mr. Rao! Ananya has been notified you are safe.",
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Mr. Rao",
                        message = "Tapped 'I am safe & doing well'. Alert cleared.",
                        tone = TimelineTone.SUCCESS,
                    ),
                ) + state.timeline,
                checkInHistory = listOf(
                    CheckInHistoryRow(
                        id = newId(),
                        time = "Today $now",
                        activity = "Safety Check-in",
                        responsible = "Mr. Rao",
                        statusLabel = "Confirmed",
                        tone = TimelineTone.SUCCESS,
                    ),
                ) + state.checkInHistory,
            )
        }
    }

    fun requestAssistance() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                escalationStatus = "Assistance Requested",
                unreadNotifications = state.unreadNotifications + 1,
                mrRaoStatusToast = "Assistance request sent to Ananya Rao and Dr. Mehta.",
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Mr. Rao",
                        message = "Requested assistance. Escalated to Ananya Rao and Dr. Mehta.",
                        tone = TimelineTone.ERROR,
                    ),
                ) + state.timeline,
            )
        }
    }

    fun confirmSureshArrival() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                mrRaoStatusToast = "Suresh arrival confirmed at $now.",
                sureshVisitStatus = VisitStatus.ACCEPTED,
                demoStep = maxOf(state.demoStep, 3),
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Mr. Rao",
                        message = "Confirmed Suresh arrived for evening visit.",
                        tone = TimelineTone.SUCCESS,
                    ),
                ) + state.timeline,
            )
        }
    }

    fun toggleSimpleConsent(role: CircleRole) {
        val now = currentTimeLabel()
        _uiState.update { state ->
            when (role) {
                CircleRole.FAMILY -> {
                    val next = !state.ananyaConsentAllowed
                    val msg = if (next) "Access updated immediately." else "Access revoked immediately."
                    state.copy(
                        ananyaConsentAllowed = next,
                        mrRaoStatusToast = msg,
                        consentRows = state.consentRows.map { row ->
                            if (row.familyEditable) {
                                row.copy(familyValue = if (next) ConsentValue.ALLOWED_CONSENT else ConsentValue.REVOKED)
                            } else row
                        },
                        consentAuditLog = listOf(
                            ConsentAuditEntry(
                                id = newId(),
                                timestamp = now,
                                message = if (next) "Restored Ananya Rao consent access." else "Revoked Ananya Rao medical access (Immediate effect).",
                            ),
                        ) + state.consentAuditLog,
                    )
                }

                CircleRole.NEIGHBOR -> {
                    val next = !state.sureshConsentShared
                    val msg = if (next) "Access updated immediately." else "Access revoked immediately."
                    state.copy(
                        sureshConsentShared = next,
                        mrRaoStatusToast = msg,
                        consentRows = state.consentRows.map { row ->
                            if (row.neighborEditable) {
                                row.copy(neighborValue = if (next) ConsentValue.ALLOWED_SHARED else ConsentValue.REVOKED)
                            } else row
                        },
                        consentAuditLog = listOf(
                            ConsentAuditEntry(
                                id = newId(),
                                timestamp = now,
                                message = if (next) "Restored Suresh preferred hours access." else "Revoked Suresh shared access (Immediate effect).",
                            ),
                        ) + state.consentAuditLog,
                    )
                }

                CircleRole.DOCTOR -> {
                    val next = !state.mehtaConsentAllowed
                    val msg = if (next) "Access updated immediately." else "Access revoked immediately."
                    state.copy(
                        mehtaConsentAllowed = next,
                        mrRaoStatusToast = msg,
                        consentRows = state.consentRows.map { row ->
                            if (row.doctorEditable) {
                                row.copy(doctorValue = if (next) ConsentValue.AUTHORIZED else ConsentValue.REVOKED)
                            } else row
                        },
                        consentAuditLog = listOf(
                            ConsentAuditEntry(
                                id = newId(),
                                timestamp = now,
                                message = if (next) "Restored Dr. Mehta authorized access." else "Revoked Dr. Mehta access (Immediate effect).",
                            ),
                        ) + state.consentAuditLog,
                    )
                }
            }
        }
    }

    // Neighbor Dashboard actions
    fun updateExpectedArrival(time: String) {
        _uiState.update { state ->
            state.copy(sureshExpectedTime = time)
        }
    }

    fun toggleNeighborAvailability() {
        _uiState.update { it.copy(sureshAvailableEvenings = !it.sureshAvailableEvenings) }
    }

    fun acceptNeighborVisit() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                demoStep = 3,
                sureshVisitStatus = VisitStatus.ACCEPTED,
                escalationStatus = "Visit Confirmed",
                unreadNotifications = maxOf(0, state.unreadNotifications - 1),
                neighborBanner = BannerNotice(
                    "You accepted the visit scheduled for ${state.sureshExpectedTime}. Ananya Rao and the AI Coordinator have been updated.",
                ),
                tasks = state.tasks.map { task ->
                    if (task.id == "visit-suresh") {
                        task.copy(
                            status = TaskStatus.ACCEPTED,
                            timeLabel = "Today • ${state.sureshExpectedTime}",
                            description = "Confirmed by Suresh at $now. Expected arrival: ${state.sureshExpectedTime}. Medical history remains protected.",
                        )
                    } else task
                },
                checkInHistory = state.checkInHistory.map { row ->
                    if (row.id == "hist-visit") {
                        row.copy(statusLabel = "Accepted", tone = TimelineTone.SUCCESS)
                    } else row
                },
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Suresh (Neighbor)",
                        message = "Explicitly accepted ${state.sureshExpectedTime} visit request.",
                        tone = TimelineTone.SUCCESS,
                    ),
                ) + state.timeline,
            )
        }
    }

    fun completeNeighborVisit() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                demoStep = 4,
                sureshVisitStatus = VisitStatus.COMPLETED,
                missedCheckIns = 0,
                lastConfirmationLabel = "Just now",
                escalationStatus = "Resolved",
                unreadNotifications = 0,
                neighborBanner = BannerNotice(
                    "Visit marked completed. Care Activity Timeline updated for Ananya Rao.",
                ),
                tasks = state.tasks.map { task ->
                    if (task.id == "visit-suresh") {
                        task.copy(
                            status = TaskStatus.COMPLETED,
                            description = "Suresh confirmed visit completion at $now. Mr. Rao is doing well.",
                        )
                    } else task
                },
                checkInHistory = state.checkInHistory.map { row ->
                    if (row.id == "hist-visit") {
                        row.copy(statusLabel = "Completed", tone = TimelineTone.SUCCESS)
                    } else row
                },
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Suresh (Neighbor)",
                        message = "Marked ${state.sureshExpectedTime} visit completed. Status updated for Ananya.",
                        tone = TimelineTone.SUCCESS,
                    ),
                ) + state.timeline,
            )
        }
    }

    fun declineNeighborVisit() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                sureshVisitStatus = VisitStatus.DECLINED,
                escalationStatus = "Reassignment Needed",
                unreadNotifications = state.unreadNotifications + 1,
                neighborBanner = BannerNotice(
                    "Visit declined. Ananya Rao and the AI Coordinator have been notified to reassign this task.",
                    isError = true,
                ),
                tasks = state.tasks.map { task ->
                    if (task.id == "visit-suresh") {
                        task.copy(
                            status = TaskStatus.DECLINED,
                            description = "Declined by Suresh at $now. Escalated to Ananya Rao for reassignment.",
                        )
                    } else task
                },
                checkInHistory = state.checkInHistory.map { row ->
                    if (row.id == "hist-visit") {
                        row.copy(statusLabel = "Declined", tone = TimelineTone.ERROR)
                    } else row
                },
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Suresh (Neighbor)",
                        message = "Declined ${state.sureshExpectedTime} visit. Reassignment requested.",
                        tone = TimelineTone.ERROR,
                    ),
                ) + state.timeline,
            )
        }
    }

    // Healthcare Pro Dashboard actions
    fun markConcernReviewed() {
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                concernReviewedByDoctor = true,
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Dr. Mehta",
                        message = "Reviewed escalated concern for Mr. Rao's missed morning check-ins.",
                        tone = TimelineTone.PRIMARY,
                    ),
                ) + state.timeline,
            )
        }
    }

    fun addFollowUpNote(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val now = currentTimeLabel()
        _uiState.update { state ->
            state.copy(
                followUpNotes = listOf(
                    FollowUpNote(
                        id = newId(),
                        timestamp = "Just now ($now)",
                        author = "Dr. Mehta",
                        text = trimmed,
                    ),
                ) + state.followUpNotes,
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Dr. Mehta",
                        message = "Added authorized coordination follow-up note.",
                        tone = TimelineTone.PRIMARY,
                    ),
                ) + state.timeline,
            )
        }
    }

    // Care Schedule actions
    fun addScheduledTask(title: String, preferredTime: String, assignee: String) {
        val trimmedTitle = title.trim()
        val trimmedTime = preferredTime.trim().ifEmpty { "4:30 PM" }
        if (trimmedTitle.isEmpty()) return
        val now = currentTimeLabel()
        _uiState.update { state ->
            val newTask = CareTask(
                id = newId(),
                title = trimmedTitle,
                timeLabel = "$trimmedTime • Assigned: $assignee",
                assignee = assignee,
                kind = TaskKind.ERRAND,
                status = TaskStatus.WAITING_ACCEPTANCE,
                description = "Awaiting explicit acceptance from $assignee.",
            )
            state.copy(
                tasks = listOf(newTask) + state.tasks,
                timeline = listOf(
                    TimelineEvent(
                        id = newId(),
                        timestampLabel = now,
                        actor = "Ananya Rao",
                        message = "Scheduled '$trimmedTitle' at $trimmedTime for $assignee.",
                        tone = TimelineTone.SECONDARY,
                    ),
                ) + state.timeline,
            )
        }
    }

    // Privacy & Consent matrix toggle
    fun toggleConsentMatrixCell(rowId: String, role: CircleRole) {
        val now = currentTimeLabel()
        _uiState.update { state ->
            var auditText = ""
            val updatedRows = state.consentRows.map { row ->
                if (row.id != rowId) {
                    row
                } else {
                    when (role) {
                        CircleRole.FAMILY -> {
                            if (!row.familyEditable) return@map row
                            val nextVal = if (row.familyValue == ConsentValue.REVOKED) {
                                ConsentValue.ALLOWED_CONSENT
                            } else {
                                ConsentValue.REVOKED
                            }
                            auditText = if (nextVal == ConsentValue.REVOKED) {
                                "Revoked Family: ${row.category} (Immediate effect)"
                            } else {
                                "Granted Family: ${row.category}"
                            }
                            row.copy(familyValue = nextVal)
                        }

                        CircleRole.NEIGHBOR -> {
                            if (!row.neighborEditable) return@map row
                            val nextVal = if (row.neighborValue == ConsentValue.REVOKED) {
                                ConsentValue.ALLOWED_SHARED
                            } else {
                                ConsentValue.REVOKED
                            }
                            auditText = if (nextVal == ConsentValue.REVOKED) {
                                "Revoked Neighbor: ${row.category} (Immediate effect)"
                            } else {
                                "Granted Neighbor: ${row.category}"
                            }
                            row.copy(neighborValue = nextVal)
                        }

                        CircleRole.DOCTOR -> {
                            if (!row.doctorEditable) return@map row
                            val nextVal = if (row.doctorValue == ConsentValue.REVOKED) {
                                ConsentValue.AUTHORIZED
                            } else {
                                ConsentValue.REVOKED
                            }
                            auditText = if (nextVal == ConsentValue.REVOKED) {
                                "Revoked Dr. Mehta: ${row.category} (Immediate effect)"
                            } else {
                                "Granted Dr. Mehta: ${row.category}"
                            }
                            row.copy(doctorValue = nextVal)
                        }
                    }
                }
            }
            if (auditText.isEmpty()) return@update state
            state.copy(
                consentRows = updatedRows,
                ananyaConsentAllowed = updatedRows.any { it.familyEditable && it.familyValue.isAllowed },
                sureshConsentShared = updatedRows.any { it.neighborEditable && it.neighborValue.isAllowed },
                mehtaConsentAllowed = updatedRows.any { it.doctorEditable && it.doctorValue.isAllowed },
                consentAuditLog = listOf(
                    ConsentAuditEntry(
                        id = newId(),
                        timestamp = now,
                        message = auditText,
                    ),
                ) + state.consentAuditLog,
            )
        }
    }

    private fun currentTimeLabel(): String = timeFormat.format(Date())

    private fun newId(): String = UUID.randomUUID().toString().take(8)

    private fun initialState(): CareCircleUiState = CareCircleUiState(
        tasks = listOf(
            CareTask(
                id = "visit-suresh",
                title = "Afternoon Home Visit & Tea",
                timeLabel = "Today • 5:00 PM",
                assignee = "Suresh (Neighbor)",
                kind = TaskKind.VISIT,
                status = TaskStatus.WAITING_ACCEPTANCE,
                description = "Assigned to Suresh (Neighbor). Task is never marked confirmed until Suresh explicitly accepts. Medical history remains hidden.",
            ),
            CareTask(
                id = "checkin-morning",
                title = "Morning Check-in (Daily)",
                timeLabel = "Today • 8:30 AM",
                assignee = "Mr. Rao",
                kind = TaskKind.CHECK_IN,
                status = TaskStatus.MISSED,
                description = "No confirmation received after 30-minute grace period. Escalated to Ananya Rao and Dr. Mehta's care queue.",
            ),
            CareTask(
                id = "checkin-evening",
                title = "Evening Check-in (Daily)",
                timeLabel = "Today • 8:00 PM",
                assignee = "Mr. Rao",
                kind = TaskKind.CHECK_IN,
                status = TaskStatus.SCHEDULED,
                description = "Automated daily well-being prompt for Mr. Rao.",
            ),
        ),
        timeline = listOf(
            TimelineEvent(
                id = "tl-1",
                timestampLabel = "09:00 AM",
                actor = "Risk Escalation Agent",
                message = "2nd morning check-in unanswered. Notified Ananya Rao.",
                tone = TimelineTone.ERROR,
            ),
            TimelineEvent(
                id = "tl-2",
                timestampLabel = "08:45 AM",
                actor = "Ananya Rao",
                message = "Assigned 5:00 PM home visit to Suresh (Neighbor).",
                tone = TimelineTone.SECONDARY,
            ),
        ),
        checkInHistory = listOf(
            CheckInHistoryRow(
                id = "hist-visit",
                time = "Today 5:00 PM",
                activity = "Afternoon Visit",
                responsible = "Suresh",
                statusLabel = "Pending",
                tone = TimelineTone.SECONDARY,
            ),
            CheckInHistoryRow(
                id = "hist-today-am",
                time = "Today 8:30 AM",
                activity = "Morning Check-in",
                responsible = "Mr. Rao",
                statusLabel = "Missed",
                tone = TimelineTone.ERROR,
            ),
            CheckInHistoryRow(
                id = "hist-yest-am",
                time = "Yesterday 8:00 AM",
                activity = "Morning Check-in",
                responsible = "Mr. Rao",
                statusLabel = "Missed",
                tone = TimelineTone.ERROR,
            ),
        ),
        followUpNotes = listOf(
            FollowUpNote(
                id = "note-1",
                timestamp = "Dec 18",
                author = "Dr. Mehta",
                text = "Requested family to confirm evening visit coverage while Ananya is travelling.",
            ),
        ),
        consentRows = listOf(
            ConsentMatrixRow(
                id = "perm-hours",
                category = "Preferred visiting hours",
                familyValue = ConsentValue.ALLOWED,
                familyEditable = false,
                neighborValue = ConsentValue.ALLOWED_SHARED,
                neighborEditable = true,
                doctorValue = ConsentValue.ALLOWED_SHARED,
                doctorEditable = true,
            ),
            ConsentMatrixRow(
                id = "perm-schedule",
                category = "Visit schedule",
                familyValue = ConsentValue.ALLOWED,
                familyEditable = false,
                neighborValue = ConsentValue.ASSIGNED_ONLY,
                neighborEditable = false,
                doctorValue = ConsentValue.ALLOWED_SHARED,
                doctorEditable = true,
            ),
            ConsentMatrixRow(
                id = "perm-medical",
                category = "Medical history",
                familyValue = ConsentValue.ALLOWED_CONSENT,
                familyEditable = true,
                neighborValue = ConsentValue.BLOCKED_DEFAULT,
                neighborEditable = false,
                doctorValue = ConsentValue.AUTHORIZED,
                doctorEditable = true,
            ),
            ConsentMatrixRow(
                id = "perm-notes",
                category = "Private notes",
                familyValue = ConsentValue.ALLOWED_CONSENT,
                familyEditable = true,
                neighborValue = ConsentValue.NOT_ALLOWED,
                neighborEditable = false,
                doctorValue = ConsentValue.AUTHORIZED,
                doctorEditable = true,
            ),
        ),
        consentAuditLog = listOf(
            ConsentAuditEntry(
                id = "audit-1",
                timestamp = "Dec 19, 08:00 AM",
                message = "Mr. Rao confirmed Medical History remains blocked for Neighbor role.",
            ),
        ),
    )
}
