# Fluid Tracker — Clinical Fluid Output Monitoring & Shift Management

A medical-grade Android application built with Jetpack Compose and Room Database designed for nurses, caregivers, and clinical teams to track, monitor, and report patient fluid output (Urine and Stoma). The app ensures patient safety with real-time threshold alerts, flexible session tracking, separate output balance calculations, caregiver handover sign-offs, and compliance-ready clinical PDF report exports.

---

## 🏥 Key Features & Core Capabilities

- **Dedicated Separate Output Totals**:
  - Distinct medical metric cards for **Urine Output (ml)** (Amber palette) and **Stoma Output (ml)** (Teal palette).
  - Combined cumulative total output display evaluated against configurable clinical thresholds (e.g., 1000ml warning threshold).
  - Dynamic visual progress indicators, percentage meters, and instant status badges.

- **Flexible Shift & Day Tracking**:
  - Dynamic shift span calculation measured from the **first recorded entry** through to the **sign-off entry**, accommodating flexible clinical routines rather than rigid clock hours.
  - Live session duration indicator (`Start Time → Now (Duration)`).
  - Historical archive of signed-off shifts with expandable logs, duration summaries, and caregiver audit trails.

- **Rapid, Glove-Friendly Data Entry**:
  - Quick-select volume presets (`+50ml`, `+100ml`, `+250ml`, `+500ml`).
  - Built-in custom high-contrast numeric keypad for fast single-handed input.
  - Urine characteristics: *Clear, Amber, Dark, Cloudy, Bloody*.
  - Stoma characteristics: *Liquid, Semi-formed, Thick, Mucus, High output*.
  - Backdating dialog for recording past measurements with customized timestamps.

- **Caregiver Handover & Digital Sign-Off**:
  - Quick caregiver switcher on the dashboard with visual staff initials.
  - Formal shift completion dialog requiring caregiver verification and total balance confirmation.

- **Automated Clinical Alert System**:
  - Live warning banner when fluid thresholds are reached or exceeded.
  - Direct SMS alert dispatching to physician or nursing supervisor contact numbers.

- **Comprehensive PDF Clinical Reports**:
  - Multi-page, formatted medical PDF reports generated on-device using Android's native Canvas & `PdfDocument` APIs.
  - Includes patient metadata header, summary tables (Urine vs Stoma), chronological log listings, and physician signature lines.
  - Direct sharing via Android System Share Sheet and printing via `PrintManager`.

- **PIN-Protected Admin & Data Retention**:
  - 4-digit master PIN protection for critical clinic configurations.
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

### Component Structure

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

## 🛡️ Security & Privacy Features

- **Isolated Internal Storage**: All clinical patient records, logs, and settings are stored strictly in the private app sandbox (`/data/data/.../databases/`), inaccessible to external non-root apps.
- **Secure File Sharing**: Exported PDF documents are shared using Android's `FileProvider` (`androidx.core.content.FileProvider`) with `grantUriPermissions`, preventing path traversal vulnerabilities and keeping temporary files in scoped app cache.
- **Data Protection Policy**: Non-destructive schema migration ensures no patient historical logs are inadvertently deleted during app updates.
- **Administrative Access Control**: Critical settings such as patient identifiers, alert phone numbers, threshold values, and data retention rules are gated by a customizable 4-digit PIN.

---

## 🛠️ Tech Stack & Dependencies

- **Language**: Kotlin 2.0+
- **UI Toolkit**: Jetpack Compose (Material Design 3)
- **Local Persistence**: Room 2.6+ with SQLite & KSP (Kotlin Symbol Processing)
- **Asynchronous Concurrency**: Kotlin Coroutines & `StateFlow` / `SharedFlow`
- **Document Rendering**: Android Native `PdfDocument` & `PrintManager`
- **Architecture**: MVVM with Unidirectional Data Flow (UDF)
- **Build Toolchain**: Gradle Kotlin DSL (`build.gradle.kts`)

---

## 📲 How to Run & Deploy

### Option 1: Run on an Android Phone
1. **Export APK**: In Google AI Studio, open the top-right menu and select **Generate APK** (or **Download APK**).
2. **Install**: Copy the `.apk` file to your Android phone, tap to open, and grant permission to *Install from unknown sources* if prompted.
3. **Launch**: Open **Fluid Tracker** from your app drawer.

### Option 2: Run via Android Studio (PC / Mac / Linux)
1. **Download Project**: Export and extract the project `.zip` from AI Studio.
2. **Open in Android Studio**: Open Android Studio, select `File` → `Open...`, and choose the project directory.
3. **Sync & Run**: Allow Gradle to sync dependencies, select a connected physical device or Android Emulator, and click **Run (▶)** (`Shift + F10`).

### Option 3: Build from Command Line (Terminal)
- **Debug APK**:
  ```bash
  gradle :app:assembleDebug
  # Output: app/build/outputs/apk/debug/app-debug.apk
  ```
- **Release APK**:
  ```bash
  gradle :app:assembleRelease
  # Output: app/build/outputs/apk/release/app-release.apk
  ```
- **Google Play App Bundle (AAB)**:
  ```bash
  gradle :app:bundleRelease
  # Output: app/build/outputs/bundle/release/app-release.aab
  ```

---

## 🔑 Initial Configuration
- **Default Admin PIN**: `1234` (Can be modified inside Admin Settings).
- **Default Threshold**: `1000 ml` per shift/monitoring window.
- **Default Caregivers**: Sarah J. (`SJ`), Mark T. (`MT`), Elena R. (`ER`).
