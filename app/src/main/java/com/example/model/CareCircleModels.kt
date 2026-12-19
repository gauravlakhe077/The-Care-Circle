package com.example.model

import androidx.compose.runtime.Immutable

enum class CareRoute(val title: String, val shortLabel: String) {
    Landing("CareCircle", "Home"),
    FamilyDashboard("Family Dashboard", "Family"),
    OlderAdultDashboard("Mr. Rao", "Mr. Rao"),
    NeighborDashboard("Neighbor Visits", "Neighbor"),
    HealthcareDashboard("Clinician View", "Doctor"),
    CareSchedule("Care Schedule", "Schedule"),
    PrivacyConsent("Privacy & Consent", "Privacy"),
}

enum class VisitStatus {
    WAITING_ACCEPTANCE,
    REMINDER_SENT,
    ACCEPTED,
    COMPLETED,
    DECLINED,
}

enum class TaskKind {
    CHECK_IN,
    VISIT,
    ERRAND,
}

enum class TaskStatus {
    MISSED,
    WAITING_ACCEPTANCE,
    REMINDER_SENT,
    ACCEPTED,
    COMPLETED,
    DECLINED,
    SCHEDULED,
}

@Immutable
data class CareTask(
    val id: String,
    val title: String,
    val timeLabel: String,
    val assignee: String,
    val kind: TaskKind,
    val status: TaskStatus,
    val description: String = "",
)

enum class TimelineTone {
    ERROR,
    SECONDARY,
    SUCCESS,
    PRIMARY,
}

@Immutable
data class TimelineEvent(
    val id: String,
    val timestampLabel: String,
    val actor: String,
    val message: String,
    val tone: TimelineTone,
)

@Immutable
data class CheckInHistoryRow(
    val id: String,
    val time: String,
    val activity: String,
    val responsible: String,
    val statusLabel: String,
    val tone: TimelineTone,
)

@Immutable
data class FollowUpNote(
    val id: String,
    val timestamp: String,
    val author: String,
    val text: String,
)

enum class CircleRole(val displayName: String, val memberName: String) {
    FAMILY("Family", "Ananya"),
    NEIGHBOR("Neighbor", "Suresh"),
    DOCTOR("Healthcare Pro", "Dr. Mehta"),
}

enum class ConsentValue(val label: String, val isAllowed: Boolean) {
    ALLOWED("Allowed", true),
    ALLOWED_SHARED("Allowed (Shared)", true),
    ALLOWED_CONSENT("Allowed (Consent)", true),
    ASSIGNED_ONLY("Assigned tasks only", true),
    AUTHORIZED("Authorized", true),
    BLOCKED_DEFAULT("Blocked by default", false),
    NOT_ALLOWED("Not allowed", false),
    REVOKED("Revoked", false),
}

@Immutable
data class ConsentMatrixRow(
    val id: String,
    val category: String,
    val familyValue: ConsentValue,
    val familyEditable: Boolean,
    val neighborValue: ConsentValue,
    val neighborEditable: Boolean,
    val doctorValue: ConsentValue,
    val doctorEditable: Boolean,
)

@Immutable
data class ConsentAuditEntry(
    val id: String,
    val timestamp: String,
    val message: String,
)

@Immutable
data class BannerNotice(
    val message: String,
    val isError: Boolean = false,
)

@Immutable
data class CareCircleUiState(
    val currentRoute: CareRoute = CareRoute.Landing,
    val backStack: List<CareRoute> = emptyList(),
    val demoStep: Int = 1,
    val missedCheckIns: Int = 2,
    val lastConfirmationLabel: String = "14h 20m",
    val responsiblePerson: String = "Suresh (Neighbor)",
    val escalationStatus: String = "Active — Family Notified",
    val sureshVisitStatus: VisitStatus = VisitStatus.WAITING_ACCEPTANCE,
    val sureshExpectedTime: String = "5:00 PM",
    val sureshAvailableEvenings: Boolean = true,
    val unreadNotifications: Int = 2,
    val mrRaoStatusToast: String? = null,
    val neighborBanner: BannerNotice? = null,
    val concernReviewedByDoctor: Boolean = false,
    val ananyaConsentAllowed: Boolean = true,
    val sureshConsentShared: Boolean = true,
    val mehtaConsentAllowed: Boolean = true,
    val tasks: List<CareTask> = emptyList(),
    val timeline: List<TimelineEvent> = emptyList(),
    val checkInHistory: List<CheckInHistoryRow> = emptyList(),
    val followUpNotes: List<FollowUpNote> = emptyList(),
    val consentRows: List<ConsentMatrixRow> = emptyList(),
    val consentAuditLog: List<ConsentAuditEntry> = emptyList(),
    val preferredWindow: String = "4:00 PM – 6:00 PM",
)
