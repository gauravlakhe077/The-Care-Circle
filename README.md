# CareCircle

**Coordinating Independent Living Care** — A native Android application built with Kotlin and Jetpack Compose that connects older adults living independently with their family members, trusted neighbors, and authorized healthcare professionals.

CareCircle enforces **explicit task acceptance**, **transparent follow-up workflows**, and **immediate, revocable consent** so no care commitment is forgotten, ignored, or assumed.

---

## Key Highlights

- **7 Synchronized Role-Based Screens** — Every view shares a single reactive `StateFlow<CareCircleUiState>` managed by `CareCircleViewModel`. Changes made in one role's dashboard immediately reflect across the rest of the circle.
- **Interactive 4-Step Coordination Scenario** — Step through a realistic care escalation workflow on the Family Dashboard (*1. Missed Check-ins → 2. AI Reminder → 3. Suresh Accepts → 4. Visit Completed*) and observe KPIs, status badges, the LangGraph coordinator pipeline, and the activity timeline update in real time.
- **Explicit Acceptance Workflow** — Assigned visits and newly scheduled errands never appear confirmed until the responsible person explicitly accepts them.
- **Privacy-First Consent & RBAC** — Role-based access controls keep sensitive medical history and private notes blocked from neighbors by default. Permission changes take effect immediately and are appended to a live Consent Audit Log.
- **Accessible & Adaptive Material 3 UI** — High-contrast semantic status palettes, `68.dp` safety action buttons for older adults, `48.dp+` minimum touch targets across interactive controls, edge-to-edge rendering, and responsive navigation (`NavigationBar` on phones, `NavigationRail` on tablets/foldables).
- **Non-Diagnostic Guardrail** — CareCircle coordinates schedules and follow-ups only; clinical decisions remain with qualified healthcare professionals.

---

## Screens & User Roles

| Screen | Role / Purpose | Key Capabilities |
| :--- | :--- | :--- |
| **Landing Overview** | Entry point & showcase | Brand hero illustration, live Mr. Rao circle status preview card, workflow explanation, privacy summary, and direct launchers for every role. |
| **Family Dashboard** | Ananya Rao *(Daughter • Travelling)* | 4-step interactive Demo Scenario stepper, escalation alert banner, 2×2 KPI summary grid, Suresh visit card (*Simulate Accept* / *Mark Completed*), morning check-in status, 5-node AI Care Coordinator state card, and live Care Activity Timeline. |
| **Older Adult Dashboard** | Mr. Rao *(Primary Resident)* | Large high-contrast one-tap **“I am safe & doing well”** and **“Request assistance”** buttons, Today's Visitor card with **“Confirm Suresh arrived”**, preferred visiting hours (`4:00 PM – 6:00 PM`), and simplified consent toggles. |
| **Neighbor Dashboard** | Suresh Nair *(Neighbor • Volunteer)* | Evening availability toggle, Privacy Guard notice, expected arrival slot picker (`5:00 PM` / `5:15 PM` / `5:30 PM`), **Accept / Complete / Decline** visit controls, and read-only Access Scope summary (medical history restricted). |
| **Healthcare Pro Dashboard** | Dr. Mehta *(Authorized Physician)* | Consent verification badge, escalated concern card with **“Mark concern as reviewed”**, authorized check-in and visit history list, and interactive follow-up note composer. |
| **Care Schedule** | Coordination planner | Preferred visiting window display, live list of recurring and today's activities, and a validated **Schedule New Care Task** form that pushes new tasks across the app awaiting explicit acceptance. |
| **Privacy & Consent** | RBAC & audit control | Stacked role-permission cards across *Family*, *Neighbor*, and *Healthcare Pro* for visiting hours, visit schedule, medical history, and private notes, paired with a real-time **Consent Audit Log**. |

---

## Design System

CareCircle faithfully implements a calm, accessible Material 3 design system crafted for trust and readability across generations.

### Color Tokens
- **Primary (Deep Teal):** `#005C55` *(Dark: `#80D5CB`)*
- **Secondary (Trust Blue):** `#006398` *(Dark: `#93CCFF`)*
- **Tertiary (Forest Green):** `#005E40` *(Dark: `#68DBA9`)*
- **Surface / Background:** `#F8F9FF` *(Dark: `#031427`)*
- **Error / Alert:** `#BA1A1A` / `#FFDAD6`
- **Semantic Success:** `#059669` / `#D1FAE5`
- **Semantic Warning:** `#B45309` / `#FEF3C7`

Full light and dark color schemes are provided in `Theme.kt`, with semantic status colors exposed via `CompositionLocalProvider` (`CareCircleThemeTokens.status`).

### Typography
Custom Google Fonts are bundled locally in `app/src/main/res/font/` for reliable offline rendering:
- **Display & Headlines:** `Besley` (`res/font/besley.ttf`)
- **Titles, Body & Labels:** `Lato` (`res/font/lato.ttf`)
- **Timestamps, Metrics & Windows:** `Spline Sans Mono` (`res/font/spline_sans_mono.ttf`, tabular numerals enabled)

---

## Architecture & Tech Stack

- **Language:** Kotlin `2.4.21`
- **UI Framework:** Jetpack Compose + Material 3 (`Compose BOM 2026.06.01`)
- **Architecture:** Single-activity MVVM with unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle`)
- **Navigation:** Adaptive shell (`CareCircleApp.kt`) with animated transitions, `BackHandler` backstack support, and a global **Roles** modal bottom sheet
- **Android Build:** Gradle Kotlin DSL, AGP `9.1.1`, `minSdk 24`, `targetSdk 37`, `compileSdk 37`, Java 11
- **Application ID:** `com.aistudio.carecircle.krvmtq`

### State Synchronization

All user actions route through `CareCircleViewModel`, keeping the following state synchronized across every screen in real time:
- Active escalation status, unread alert count, and consecutive missed check-ins
- Neighbor visit status, selected arrival time, and evening availability
- Care task schedule (pre-seeded + user-created errands)
- Care Activity Timeline and Doctor check-in history
- Dr. Mehta's concern review status and authorized follow-up notes
- Mr. Rao's simple consent toggles, full RBAC matrix, and Consent Audit Log

---

## Project Structure

```text
app/src/main/
├── java/com/example/
│   ├── MainActivity.kt                        # Edge-to-edge activity hosting CareCircleApp
│   ├── model/
│   │   └── CareCircleModels.kt                # Immutable state models, routes, enums
│   ├── viewmodel/
│   │   └── CareCircleViewModel.kt             # Shared reactive StateFlow & business logic
│   └── ui/
│       ├── CareCircleApp.kt                   # Adaptive NavigationBar / NavigationRail + Role switcher
│       ├── components/
│       │   └── CareCircleComponents.kt        # Brand mark, CareCard, StatusBadge, NoticeBanner, buttons
│       ├── screens/
│       │   ├── LandingScreen.kt               # Landing overview & hero artwork
│       │   ├── FamilyDashboardScreen.kt       # Ananya Rao dashboard & 4-step demo stepper
│       │   ├── OlderAdultDashboardScreen.kt   # Mr. Rao high-contrast accessible view
│       │   ├── NeighborDashboardScreen.kt     # Suresh visit acceptance & scope view
│       │   ├── HealthcareDashboardScreen.kt   # Dr. Mehta escalation review & notes
│       │   ├── CareScheduleScreen.kt          # Smart scheduling & task creation form
│       │   └── PrivacyConsentScreen.kt        # RBAC matrix & live Consent Audit Log
│       └── theme/
│           ├── Color.kt                       # Light, dark, and semantic status palettes
│           ├── Shape.kt                       # Rounded corner system tokens
│           ├── Theme.kt                       # CareCircleTheme & CareCircleThemeTokens
│           └── Type.kt                        # Besley, Lato, and Spline Sans Mono typography
└── res/
    ├── drawable/                              # Adaptive icon layers & hero illustration
    ├── font/                                  # Locally bundled .ttf fonts
    ├── mipmap-*/                              # Custom square & round launcher PNGs (mdpi–xxxhdpi)
    └── values/                                # App name, strings, colors, themes
```

---

## Getting Started

### Prerequisites
- Android Studio (latest stable release with JDK 11+)
- Android SDK matching `compileSdk = 37`

### Build & Run
1. Clone or open the project directory in Android Studio.
2. Allow Gradle to sync dependencies.
3. Build the debug APK from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```
4. Install and launch on an emulator or physical device running Android 7.0 (API 24) or higher.

> **Note:** CareCircle runs out of the box with pre-seeded live demo state for Mr. Rao's care circle—no sign-in, backend setup, or API keys are required to explore the full multi-role workflow.

---

## Disclaimer

CareCircle is a **non-diagnostic care coordination prototype**. It does not provide medical advice, diagnosis, or automated clinical decision-making. All clinical evaluations and decisions remain the responsibility of qualified healthcare professionals.
