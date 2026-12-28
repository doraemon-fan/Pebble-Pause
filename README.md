# PebblePause — Tablet-First Digital Wellbeing Companion

**PebblePause** is a local-first, tablet-first Android Digital Wellbeing application designed primarily for the **Motorola moto pad 60 Pro** (12.7", 2944 × 1840, 16:10, Android 14+) while remaining compatible with standard Android phones.

> *"Don't measure how little someone uses their phone. Help them spend their time in a way they don't regret."*

---

## Key Capabilities

- **Intentional App Opening:** Choose why you're opening a distracting app (*Take a break*, *Avoiding work*, *Just browsing*) with a configurable 15-second reflective pause.
- **Multi-App & Group Budgets:** Track any user-selected launchable app (Instagram, YouTube, Reddit, X, games, etc.) with per-app and combined group daily budgets (without double-counting).
- **Session Management:** Presets (5/10/15/20m or custom), live session timer, prolonged usage nudges, and finite deliberate extensions.
- **Session Check-in & Trigger Journal:** 2-tap post-session reflection (*Accomplished intention?* + *How do you feel?*) stored locally in Room.
- **Behavioral Intelligence:** Rapid reopen detection, optional/scheduled/adaptive friction, Focus Windows, and Bedtime Guard.
- **Tablet-First Adaptive UI:** Material 3 + Material 3 Adaptive navigation rail on tablet landscape/portrait, bottom navigation on compact windows, multi-column dashboard, and light/dark themes.
- **Privacy-First:** 100% offline/local storage (Room + DataStore), JSON/CSV export, and permanent local data deletion.

---

## Project Structure

```text
app/
  src/main/java/com/pebblepause/app/
    core/
      design/        # Theme, color tokens, typography, PebblePause logo & mascot
      navigation/    # Adaptive NavigationSuiteScaffold & routes
      permissions/   # UsageStats, Notifications, optional Overlay helpers
      database/      # Room database, DAOs, entities
      data/          # Repositories & DataStore preferences
      domain/        # Session, budget, adaptive intervention, insights logic
    features/
      onboarding/    # Onboarding & permission setup
      dashboard/     # Tablet-first home dashboard
      app_selection/ # App discovery, selection & per-app config
      sessions/      # Intent selection, 15s pause, active session, check-in
      journal/       # Usage trigger journal & entry details
      analytics/     # Weekly/monthly analytics & personal insights
      schedules/     # Focus windows, bedtime guard, group budgets
      settings/      # General settings, privacy & data export/delete
    services/
      usage_tracking/# UsageStatsManager & UsageEvents aggregator
      session_engine/# Foreground session & rapid reopen state
      intervention_engine/ # Deterministic adaptive rule evaluator
      notifications/ # Notification channels & reminder scheduler
```

---

## Building & Installing on Motorola moto pad 60 Pro

### Prerequisites
- Android Studio / Android SDK (`compileSdk 35`, `minSdk 26`, `targetSdk 35`)
- `ANDROID_HOME` set (or `sdk.dir=...` in `local.properties`)
- JDK 17 or 21+

### Build & Test Commands
```powershell
# Run unit tests
.\gradlew testDebugUnitTest

# Build debug APK
.\gradlew assembleDebug

# Install on connected moto pad 60 Pro via USB debugging
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### Environment Status Note
In the current workspace environment, `ANDROID_HOME` / Android SDK is not installed and no physical `moto pad 60 Pro` is attached via ADB. See [DEVELOPMENT_PROGRESS.md](docs/DEVELOPMENT_PROGRESS.md) for the exact list of items pending SDK compilation and physical device verification.
