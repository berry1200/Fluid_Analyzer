# Fluid Tracker — Clinical Fluid Output Monitoring & Shift Management

A medical-grade Android application built with Jetpack Compose and Room Database designed for nurses, caregivers, and clinical teams to track, monitor, and report patient fluid output (Urine and Stoma). The app ensures patient safety with real-time threshold alerts, flexible session tracking, separate output balance calculations, caregiver handover sign-offs, and compliance-ready clinical PDF report exports.

---

## 🏥 Key Features & Core Idea

- **Dedicated Separate Output Totals**:
  - Distinct medical metric cards for **Urine Output (ml)** (Amber theme) and **Stoma Output (ml)** (Teal theme).
  - Combined cumulative total output display against daily medical limits (e.g., 1000ml warning threshold).
  - Visual color-coded progress indicators and instant status badges.

- **Flexible Shift & Day Tracking**:
  - Shift timing adapts dynamically to the **first recorded entry** through to the **sign-off entry**, accommodating flexible real-world care routines rather than rigid clock hours.
  - Live session duration indicator (`Start Time → Now (Duration)`).
  - Historical archive of signed-off days with expandable logs, duration summaries, and caregiver audit trails.

- **Rapid, Glove-Friendly Data Entry**:
  - Quick-select volume presets (`+50ml`, `+100ml`, `+250ml`, `+500ml`).
  - Built-in custom high-contrast numeric keypad for fast single-hand data entry.
  - Urine characteristics: *Clear, Amber, Dark, Cloudy, Bloody*.
  - Stoma characteristics: *Liquid, Semi-formed, Thick, Mucus, High output*.
  - Backdating dialog for recording past entries with custom timestamps.

- **Caregiver Handover & Digital Sign-Off**:
  - Quick caregiver switcher on the dashboard.
  - Formal shift completion dialog requiring caregiver selection and confirming total fluid balances.

- **Automated Clinical Alert System**:
  - Live warning banner when fluid thresholds are reached or exceeded (e.g., ≥1000 ml).
  - Integrated SMS alert dispatching to physician or nursing supervisor contact numbers.

- **Comprehensive PDF Clinical Reports**:
  - Generates multi-page, formatted medical PDF reports directly on-device using Android's native Canvas & `PdfDocument` APIs.
  - Includes patient header, summary tables (Urine vs Stoma), chronological log listings, and physician signature lines.
  - Direct sharing via Android System Share Sheet and printing via `PrintManager`.

- **PIN-Protected Admin & Data Retention**:
  - 4-digit master PIN protection for critical clinic settings.
  - Configurable alert thresholds and SMS notification numbers.
  - Caregiver team management (Add/Remove staff with custom initials).
  - Automatic and manual data retention policies (7, 14, 30, 90 days, or unlimited).

---

## 🏛️ Application Architecture

The application follows the **MVVM (Model-View-ViewModel)** architectural pattern with **Clean Architecture** principles and single-source-of-truth reactive data streams.

```
                  ┌──────────────────────────────────────────┐
                  │          Jetpack Compose UI              │
                  │  (Dashboard, Entry, Logs, Admin, PDF)    │
                  └────────────────────▲─────────────────────┘
                                       │ StateFlow / Events
                  ┌────────────────────┴─────────────────────┐
                  │              FluidViewModel              │
                  │   (Combines Room Flows, UiState Engine)  │
                  └────────────────────▲─────────────────────┘
                                       │ Coroutines / Repository
                  ┌────────────────────┴─────────────────────┐
                  │             FluidRepository              │
                  │      (Business Logic, Calculations)      │
                  └─────────▲──────────────────────▲─────────┘
                            │                      │
       ┌────────────────────┴────────┐   ┌─────────┴────────────────────┐
       │     Room Local Database     │   │      System Services         │
       │  (Shifts, Logs, Caregivers) │   │ (PdfGenerator, AlertManager) │
       └─────────────────────────────┘   └──────────────────────────────┘
```

### Component Breakdown

| Layer / Module | Key Files | Description |
| :--- | :--- | :--- |
| **UI Screens** | `MainDashboardScreen.kt`, `AdminSettingsScreen.kt`, `PdfReportScreen.kt` | Material 3 top-level composable screens with smooth navigation. |
| **UI Components** | `HeroProgressDashboard.kt`, `DataEntryModule.kt`, `RecentLogsModule.kt`, `SignOffShiftDialog.kt`, `CustomNumpad.kt`, `BackdateDialog.kt`, `AlertTriggerBanner.kt` | Modular, accessible UI widgets with test tags and clinical color palettes. |
| **ViewModel** | `FluidViewModel.kt` | Manages `FluidUiState` using Kotlin Flow `combine` to aggregate database queries in real-time. |
| **Data Layer** | `FluidRepository.kt`, `AppDatabase.kt`, `FluidDao.kt` | Room SQLite abstraction handling reactive queries, shift transitions, and auto-purging. |
| **Domain Models** | `OutputLog.kt`, `Shift.kt`, `Caregiver.kt`, `ClientSettings.kt`, `ShiftSummary.kt` | Immutable data structures modeling clinical events and configurations. |
| **PDF Generation** | `PdfReportGenerator.kt` | Native Android `PdfDocument` engine formatting pixel-perfect clinical balance sheets. |
| **Services** | `AlertManager.kt` | Handles clinical threshold notifications and SMS intent dispatch. |

---

## 🛠️ Tech Stack & Libraries

- **Language**: 100% Kotlin
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Local Database**: Room 2.6+ with SQLite & KSP
- **Asynchronous Flow**: Kotlin Coroutines & StateFlow
- **Reporting Engine**: Android Native `PdfDocument` & `PrintManager`
- **Architecture**: MVVM with unidirectional data flow (UDF)
- **Build System**: Gradle Kotlin DSL (`build.gradle.kts`)

---

## 🚀 Getting Started

1. **Prerequisites**: Android Studio Ladybug or later, Android SDK 35 (Minimum SDK 26).
2. **Build and Run**:
   ```bash
   gradle :app:assembleDebug
   ```
3. **Launch the App**:
   Open **Fluid Tracker** from the Android launcher or emulator home screen.
4. **Default Admin PIN**: `1234` (Configurable in Settings).
