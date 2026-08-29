# MEMORY.md — Fluid Tracker Architecture, Context & Roadmap

## 1. Project Overview & Philosophy
**Fluid Tracker** is an offline-first, clinical fluid balance tracking Android application. It provides real-time recording, visualization, and reporting of a patient's **Urine** and **Stoma** outputs across flexible working shifts and 24-hour monitoring periods.

### Design Principles
1. **Safety & Clarity**: High-contrast, color-coded visual cues (Amber for Urine, Teal for Stoma, Crimson for Alerts).
2. **Speed & Ergonomics**: Glove-friendly UI with large touch targets (≥48dp) and custom numeric keypad.
3. **Flexible Timing**: Dynamically computes shift spans from the first recorded log to sign-off, without enforcing arbitrary cutoff times.
4. **Data Integrity & Compliance**: Room SQLite persistence, structured caregiver handover audit trails, and self-contained clinical PDF export without third-party cloud dependencies.

---

## 2. Core Domain Models & Database Schema

### Entities (`com.example.data.model`)

1. **`OutputLog`** (`output_logs` table)
   - `id`: Long (Auto-increment Primary Key)
   - `shiftId`: Long (Foreign key linking to active/historical `Shift`)
   - `timestamp`: Long (Millisecond epoch time of log)
   - `type`: String (`"Urine"` or `"Stoma"`)
   - `urineMl`: Int (Volume in ml if urine)
   - `stomaMl`: Int (Volume in ml if stoma)
   - `urineColor`: String (e.g., `"Amber"`, `"Clear"`, `"Cloudy"`, `"Dark"`, `"Bloody"`)
   - `stomaType`: String (e.g., `"Liquid"`, `"Semi-formed"`, `"Thick"`, `"Mucus"`)
   - `notes`: String
   - `caregiverName`: String (Name of the logging staff member)

2. **`Shift`** (`shifts` table)
   - `id`: Long (Auto-increment Primary Key)
   - `startTime`: Long (Session start timestamp)
   - `endTime`: Long (Session completion / sign-off timestamp)
   - `isActive`: Boolean (`true` for current open session, `false` once signed off)
   - `signedOffBy`: String? (Name of caregiver completing the shift)
   - `totalOutputMl`: Int (Frozen total upon sign-off)

3. **`Caregiver`** (`caregivers` table)
   - `id`: Long (Auto-increment Primary Key)
   - `name`: String (Full name)
   - `initials`: String (Short identifier, e.g. `"SC"`, `"JR"`)
   - `isActive`: Boolean

4. **`ClientSettings`** (`client_settings` table, Singleton row `id = 1`)
   - `alertThresholdMl`: Int (Default: `1000`)
   - `adminPin`: String (Default: `"1234"`)
   - `retentionDays`: Int (Default: `30` days; `0` = indefinite)
   - `alertPhoneNumber`: String
   - `patientName`: String
   - `patientRoom`: String
   - `patientHospitalNumber`: String

5. **`ShiftSummary`** (Composite Domain Model)
   - Encapsulates `Shift`, associated `List<OutputLog>`, separate `totalUrineMl`, `totalStomaMl`, `totalOutputMl`, `isAlert`, `firstEntryTime`, `lastEntryTime`, and `flexibleDurationText`.

---

## 3. State Management & ViewModel Architecture

### Reactive Data Pipeline (`FluidViewModel.kt`)
`FluidViewModel` establishes a single unified `StateFlow<FluidUiState>` combining multiple reactive Room flows:
1. `currentShiftFlow`: Active unclosed shift entity.
2. `activeLogsFlow`: Reactive query for all logs matching `activeShift.id`.
3. `completedShiftsFlow`: All finalized historical shifts.
4. `caregiversFlow`: Roster of active medical staff.
5. `settingsFlow`: Client configuration and threshold settings.

### Computed Metrics in UiState
- `activeShiftUrineSum`: `activeLogs.sumOf { it.urineMl }`
- `activeShiftStomaSum`: `activeLogs.sumOf { it.stomaMl }`
- `activeShiftTotal`: `activeShiftUrineSum + activeShiftStomaSum`
- `activeShiftFirstEntryTime`: Earliest timestamp among current active logs.
- `activeShiftDurationText`: Formatted duration from first log to present (e.g., `8h 15m`).
- `isThresholdBreached`: `activeShiftTotal >= settings.alertThresholdMl`.

---

## 4. Key Business Logic & Algorithms

### Shift Lifecycle & Flexible Timing
1. **Creation**: When no active shift exists, `ensureActiveShiftExists()` creates a new `Shift(isActive = true)`.
2. **Flexible Duration**: Shift start is displayed based on `minOfOrNull { it.timestamp }`. If no entries exist, it indicates `"No entries"`.
3. **Sign-Off Handover**:
   - `signOffActiveShift(staffName)` freezes the shift record with total output volumes.
   - Sets `isActive = false` and writes `signedOffBy = staffName`.
   - Immediately provisions a fresh active `Shift` ready for the incoming shift or subsequent day.

### Data Retention & Auto-Purge
- When `retentionDays > 0`, `purgeOldLogs(retentionDays)` deletes shift records and associated output logs older than `System.currentTimeMillis() - (retentionDays * 86_400_000L)`.

### PDF Report Engine (`PdfReportGenerator.kt`)
- Generates standard A4 PDF document (`android.graphics.pdf.PdfDocument`).
- Custom canvas drawing routines for header banners, patient metadata blocks, summary KPI badges, high-contrast log tables, and medical sign-off boxes.
- Direct output to `FileProvider` cache with `ACTION_SEND` and `PrintManager` support.

---

## 5. Completed Milestones

- [x] Medical-grade Jetpack Compose M3 layout with clinical color harmony (Clinical Blue, Urine Amber, Stoma Teal, Alert Red).
- [x] Fast data entry module with volume quick-chips (`+50`, `+100`, `+250`, `+500`), tactile custom numpad, and characteristic tags.
- [x] Separate Urine and Stoma output totals on dashboard and completed shift summaries.
- [x] Flexible session duration tracking from first log to sign-off.
- [x] Shift sign-off handover dialog with review of individual totals.
- [x] Expandable completed days history with chronological log breakdown.
- [x] Real-time threshold alert banner and SMS dispatch integration.
- [x] Backdate dialog for logging retrospective measurements.
- [x] PIN-protected Admin Settings screen (PIN change, threshold limits, caregiver roster, phone numbers, data retention policies).
- [x] On-device PDF clinical report generator with print and share features.
- [x] Android launcher icon and metadata synchronization.

---

## 6. Future Development Roadmap

### Phase 1: Fluid Intake & Net Balance Tracking
- **Intake Logging**: Add tracking for oral fluids, IV infusions, enteral feeds, and total parenteral nutrition (TPN).
- **Net Balance Calculator**: Real-time computation of `Net Fluid Balance = Total Intake (ml) - Total Output (ml)` (Positive/Negative fluid status).
- **Cumulative 7-Day Balance Curve**: Graphical line charts (using Vico or Canvas) displaying net balance trends over a 7-day hospital stay.

### Phase 2: Clinical AI Insights (Gemini API Integration)
- **Anomaly Detection**: Highlight sudden drops in urine output (oliguria/anuria warnings) or abnormal stoma spikes (high output stoma risk).
- **Automated Clinical Shift Summary**: Use Gemini model to generate a concise, SBAR-formatted (Situation, Background, Assessment, Recommendation) nursing handover text from recorded logs.
- **Visual Stoma & Urine Inspection**: Camera integration allowing caregivers to capture fluid photos with AI-assisted color classification.

### Phase 3: Multi-Patient Ward Management & Tablet View
- **Multi-Patient Roster**: Switch between multiple patient beds/rooms within a single ward view.
- **Adaptive Tablet Dual-Pane**: List-detail layout displaying patient list on the left and active fluid balance dashboard on the right.
- **FHIR / HL7 Interoperability**: Export fluid balance data in standardized JSON/FHIR format for EHR/EMR integration (e.g., Epic, Cerner).

### Phase 4: Hardware & Sensor Integrations
- **Bluetooth Digital Scale / Smart Drainage Bag**: Direct BLE connection to digital measuring containers or smart drainage meters for automatic volume logging.
- **Biometric Nurse Authentication**: Fingerprint/Face Unlock for rapid shift sign-off without manual PIN entry.
