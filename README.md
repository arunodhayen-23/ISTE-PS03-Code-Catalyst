# FireSafe System - Modern Fire Safety & Inspection Management App

FireSafe System is a comprehensive, production-ready Android application built with **Kotlin** and **Jetpack Compose**. Designed for field inspectors, facility managers, and safety auditors, it provides real-time floor plan mapping, offline-first sync capability, hazard escalations, and automated compliance reporting.

---

## 🌟 Key Features

- 📍 **Interactive Floor Plan Mapping & Equipment Pinning**:
  - Interactive multi-floor canvas (Floor 1, Floor 2, Basement, Roof) with zoom/pan capabilities.
  - Drop safety equipment pins (Fire Extinguishers, Smoke Detectors, Hydrants, Alarm Panels, Emergency Exits).
  - Status color coding (Operational, Needs Service, Critical Hazard).

- 📋 **Digital Inspection Workflows**:
  - Guided step-by-step checklist with offline draft saving.
  - Automatic compliance score calculation based on mandatory standards.
  - Photo attachment capture & inspector signature canvas.

- 🚨 **Rapid Incident Escalation & Hazard Control**:
  - One-tap emergency escalation button for immediate field alerts.
  - Severity tracking (Critical, High, Medium, Low) with priority resolution queues.
  - Urgent banner notifications across the system.

- 🔄 **Offline-First Synchronization Engine**:
  - Room Local Database (`FireSafetyDatabase`) for seamless offline operation.
  - Conflict resolution engine (Server-wins / Client-wins strategy) for pending offline edits.
  - Real-time cloud connectivity status chip.

- 📊 **Facility Analytics & Audit Export**:
  - Interactive compliance charts and breakdown metrics.
  - Automated report generation in PDF and CSV format for audit compliance.

- 🔐 **Admin RBAC & Biometrics**:
  - Role-Based Access Control (Inspector, Facility Admin, Safety Auditor).
  - Biometric lock and mock PIN security for restricted administrative functions.

---

## 🛠️ Built With

- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Database**: Room Database with KSP & Kotlin Coroutines Flow
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture
- **State Management**: StateFlow & Jetpack Lifecycle
- **Theme**: Clean Minimalist slate & modern high-contrast safety accents

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug (2024.2.1+) or newer
- JDK 17
- Android SDK 26+ (Android 8.0 Oreo or higher)

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/arunodhayen-23/ISTE-PS03-Code-Catalyst.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Run on an Android Emulator or physical device (`minSdk 26`).

---

## 📜 License
Licensed under the Apache 2.0 License.
