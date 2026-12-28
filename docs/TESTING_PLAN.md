# Testing Plan

## 1. Unit Tests (`app/src/test/`)
- `SessionAggregatorTest`: Verify `ACTIVITY_RESUMED` / `ACTIVITY_PAUSED` pairing, debouncing, and midnight boundary splitting.
- `GroupBudgetCalculatorTest`: Verify group totals never double-count overlapping or multi-app usage.
- `RapidReopenDetectorTest`: Verify sliding-window detection (e.g., 3 opens within 15 minutes).
- `AdaptiveInterventionEngineTest`: Verify deterministic rules for Focus Windows, Bedtime Guard, rapid reopen, budget warnings, and finite extensions.
- `InsightsGeneratorTest`: Verify minimum sample thresholds and non-judgmental insight generation.

## 2. UI & Adaptive Layout Tests (`app/src/androidTest/`)
- Navigation across Dashboard, Apps, Sessions, Journal, Analytics, Schedules, and Settings.
- Window-size adaptation checks (compact vs. expanded tablet layouts).

## 3. Physical Device Verification (`moto pad 60 Pro`)
- Install debug APK via `adb install`.
- Verify 2944 × 1840 landscape, 1840 × 2944 portrait, split-screen, light/dark themes, and font scaling.
- Verify `UsageStatsManager` tracking accuracy against a stopwatch and notification delivery.
