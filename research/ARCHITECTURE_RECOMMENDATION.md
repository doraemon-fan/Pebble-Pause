# Architecture Recommendation

## 1. Recommended Approach: Option B (Companion Digital Wellbeing App + Official Instagram App)

Rather than attempting to embed Instagram's proprietary Reels feed, the recommended architecture is a **local-first Android Digital Wellbeing companion** that:
1. Provides a clean, modern dashboard for Instagram usage, limits, trends, and break management.
2. Launches the official Instagram app (`com.instagram.android`) directly from the dashboard.
3. Monitors `com.instagram.android` foreground sessions via `UsageStatsManager` / `UsageEvents`.
4. Enforces soft limits via `NotificationManager` and `SYSTEM_ALERT_WINDOW` break overlays.
5. Keeps **Reels-specific detection** (`AccessibilityService` / `MediaSessionManager`) as an **optional, isolated module** pending PoC validation.

---

## 2. Architecture Diagram

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose)"]
        Dash["DashboardScreen\n(Today, Remaining, Trends)"]
        Limits["Limits & ScheduleScreen\n(Daily/Session/Quiet Hours)"]
        Break["BreakOverlayActivity / OverlayView\n(Soft Enforcement)"]
        Launch["LaunchInstagramAction\n(Intent to com.instagram.android)"]
    end

    subgraph Domain["Domain & Policy Engine"]
        SessionEngine["SessionAggregator\n(UsageEvents -> Sessions)"]
        LimitEval["LimitEvaluator\n(Daily, Session, Weekday/Weekend)"]
        ReminderMgr["SmartReminderScheduler"]
    end

    subgraph Data["Local Data Layer (On-Device Only)"]
        RoomDB["Room Database\n(Sessions, DailyStats, Limits)"]
        Prefs["DataStore\n(Settings, Quiet Hours)"]
        Exporter["CsvJsonExporter\n(Storage Access Framework)"]
    end

    subgraph Platform["Android System & Optional Detectors"]
        USM["UsageStatsManager / UsageEvents\n(Core Baseline)"]
        MSM["MediaSessionManager\n(Experimental Playback Signal)"]
        A11y["AccessibilityService\n(Optional Reels View Detector)"]
    end

    USM --> SessionEngine
    MSM -.-> SessionEngine
    A11y -.-> SessionEngine
    SessionEngine --> RoomDB
    RoomDB --> LimitEval
    Prefs --> LimitEval
    LimitEval --> ReminderMgr
    ReminderMgr --> Break
    Dash --> RoomDB
    Limits --> Prefs
    Dash --> Exporter
    Launch -->|"Intent"| IG["Official Instagram App\n(com.instagram.android)"]
```

---

## 3. Module Responsibilities

- **`app` / `ui` (Jetpack Compose):** Dashboard, charts, limit configuration, onboarding (Usage Access & Notification permission flows), and 1-tap Instagram launcher.
- **`tracking`:**
  - `UsageEventsTracker`: Queries `UsageStatsManager.queryEvents()` for `com.instagram.android` `ACTIVITY_RESUMED` / `ACTIVITY_PAUSED` events and computes session boundaries.
  - `OptionalReelsDetector` (feature-flagged): Isolated interface for `MediaSessionManager` / `AccessibilityService` experiments.
- **`wellbeing-engine`:** Evaluates daily/session/weekday-weekend limits, quiet hours, and triggers break reminders.
- **`storage`:** Room database for session history + DataStore for preferences + local CSV/JSON export.

---

## 4. Permission Model & Privacy

- **Required:** `PACKAGE_USAGE_STATS` (user-granted in Settings), `POST_NOTIFICATIONS` (Android 13+).
- **Optional:** `SYSTEM_ALERT_WINDOW` (for floating timer / break overlay), `BIND_ACCESSIBILITY_SERVICE` (only if Reels-specific detection is enabled, with prominent in-app disclosure and **without** `isAccessibilityTool="true"`).
- **Privacy:** All usage data is stored locally in Room/DataStore; zero network transmission of personal usage history.

---

## 5. Key Risks & Mitigations

| Risk | Impact | Mitigation |
| --- | --- | --- |
| **Google Play `AccessibilityService` rejection** | App removed or rejected | Keep `AccessibilityService` optional/omitted in v1; follow prominent in-app disclosure rules if added. |
| **OEM background process killing** | Missed limit alerts | Use `WorkManager` + lightweight foreground-aware checks on screen-on/unlock. |
| **Reels-only time inaccuracy** | User confusion | Report **Total Instagram Time** as primary metric; label Reels-specific time as experimental if enabled. |
