# PebblePause — First-Time Use & Feature Tutorial

Welcome to **PebblePause**, your local-first digital wellbeing companion designed for the **Motorola moto pad 60 Pro** and Android devices.

---

## 1. First-Time Setup

1. **Install the APK**
   - Download `app-debug.apk` from GitHub Actions Artifacts (or build locally) and tap it on your tablet to install (allow *Install unknown apps* if prompted).
2. **Grant Usage Access (Recommended)**
   - On the Welcome screen, tap **Grant Usage Access**, find **PebblePause** in Android's Usage Access list, and toggle it **On**.
   - Return to PebblePause and tap **Refresh Status**.
   - *Why:* This allows Android's `UsageStatsManager` to measure foreground time locally on your device.
3. **Allow Notifications**
   - Tap **Allow Notifications** so PebblePause can send gentle session-end, prolonged-usage, and bedtime reminders.
4. **Tap "Continue to Dashboard"** to enter the app.

---

## 2. Feature-by-Feature Walkthrough

### A. Selecting & Configuring Apps (`Apps` Tab)
- Browse or search your installed launchable apps (Instagram, YouTube, Reddit, X, games, etc.).
- Toggle **On** the apps you want to manage.
- Tap **Configure** on any selected app to customize:
  - **Daily Budget** (e.g., 40 minutes).
  - **Intentional Pause** duration (0–45 seconds; default 15s).
  - **Max Extensions** per session (finite limit, e.g., 2 extensions).
  - **Friction Mode:** `Off`, `Always enabled`, `During time windows`, or `On behavioral triggers` (rapid reopening).

### B. Intentional App Opening (`Home` Tab)
- Tap **Open** next to any monitored app on the Home dashboard.
- **Step 1 — Choose your intention:**
  - *I want to take a break*
  - *I'm avoiding work*
  - *Just browsing*
  - *Custom intention*
- **Step 2 — Pick a session preset** (e.g., 5m, 10m, 15m, 20m).
- **Step 3 — Intentional Pause:** If friction is active (e.g., Focus Window, Bedtime Guard, Rapid Reopen, or Always), PebblePause displays a friendly countdown and explains *why* the pause was triggered.
- **Step 4 — Open App & Live Timer:** Tap **Open [App]** to launch the official app while PebblePause tracks your planned vs. elapsed time.

> **Important Android Note:** Launching an app *through PebblePause* provides the full pre-launch pause. If you open an app directly from your tablet's home screen, Android's `UsageStatsManager` still measures your foreground usage, and PebblePause detects rapid reopens and budget totals.

### C. Session Extensions & 2-Tap Check-in
- While a session is active, you can use **Extend +5m** up to your configured maximum (never unlimited).
- When finished, tap **End Session & Check-in**:
  - *"Did you accomplish what you intended?"* (`Yes` / `Partially` / `No`)
  - *"How do you feel now?"* (`Refreshed` / `Neutral` / `Drained`)
  - Optional short note, then **Save Reflection** (or **Dismiss**).

### D. Usage Trigger Journal (`Journal` Tab)
- Browse your chronological session log: app name, timestamp, intention, planned vs. actual duration, extensions used, check-in outcomes, and personal notes.

### E. Focus Windows, Bedtime Guard & Group Budgets (`Schedules` Tab)
- **Bedtime Guard:** Toggle on to apply a calmer, longer pause during wind-down hours.
- **Focus Windows:** Add scheduled windows (e.g., 9:00–12:00) where your configured pause applies.
- **Application Groups:** Combine multiple apps (e.g., Instagram + YouTube as *Short-form content*) under one shared daily budget without double-counting overlapping time.

### F. Analytics & Insights (`Insights` Tab)
- View average session length, how often sessions exceed planned duration, 7-day measured usage, intention distribution, and non-judgmental local pattern insights.

### G. Privacy & Data Management (`Settings` Tab)
- All data stays 100% on your device.
- Tap **Export Journal JSON** to view/export your local session history, or **Delete All Journal Data** to wipe it permanently.
