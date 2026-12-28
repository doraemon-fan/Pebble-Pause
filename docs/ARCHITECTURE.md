# Architecture — PebblePause

## 1. High-Level Architecture
PebblePause follows a local-first, single-activity Jetpack Compose architecture with Material 3 Adaptive navigation (`NavigationSuiteScaffold`) and clean separation between:
- **UI (`features/*` + `core/design`):** Stateless Compose screens driven by `StateFlow` ViewModels.
- **Domain (`core/domain` + `services/*`):** Pure Kotlin session aggregation, rapid reopen detection, deterministic adaptive intervention rules, budget accounting (without group double-counting), and local insights generation.
- **Data (`core/database` + `core/data`):** Room database (sessions, app configs, groups, schedules, journal entries) + DataStore preferences.
- **Platform (`services/usage_tracking`, `services/notifications`, `core/permissions`):** `UsageStatsManager` / `UsageEvents`, `PackageManager`, `NotificationManager`, and `WorkManager`.

## 2. Data & Tracking Flow
1. `UsageStatsTracker` queries `UsageStatsManager.queryEvents()` for monitored packages (`ACTIVITY_RESUMED` / `ACTIVITY_PAUSED`).
2. `SessionAggregator` reconciles foreground intervals, handles midnight day boundaries in local timezone, and computes per-app and deduplicated group totals.
3. `RapidReopenDetector` tracks open events within a sliding window (e.g. 3 opens in 15 minutes).
4. `AdaptiveInterventionEngine` evaluates deterministic local rules (active Focus Window, Bedtime Guard, rapid reopen, budget near/exceeded, extension limit) and produces an explainable `InterventionDecision`.
5. `SessionViewModel` & `UsageTriggerJournal` persist session intentions, actual duration, extensions, and 2-tap check-in outcomes in Room.
