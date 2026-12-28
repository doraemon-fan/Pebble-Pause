# Feature Feasibility Matrix

| Feature | Feasibility | Supported Approach | Required Permissions | Limitations |
| --- | --- | --- | --- | --- |
| **Personalized Reels feed inside our app** | Not feasible through supported interfaces | None (Meta Graph API has no consumer feed endpoint; APK classes cannot be reused) | N/A | Must launch official Instagram app instead |
| **Existing account & Reels recommendation algorithm** | Fully feasible (via official app) / Not feasible (custom UI) | Launch `com.instagram.android` via Android `Intent` / deep link | None | Requires official Instagram app installed |
| **Likes, comments, sharing, saving** | Fully feasible (via official app) / Not feasible (custom UI) | Handled natively inside `com.instagram.android` | None | Cannot be proxied through third-party UI |
| **WebView-based Instagram Reels** | Experimental | Android `WebView` loading `instagram.com/reels/` | `INTERNET` | Fragile DOM/auth, inferior playback vs. `HeroPlayer`, ToS/Play policy risk |
| **Total daily/weekly/monthly Instagram foreground time** | Fully feasible | `UsageStatsManager` + `UsageEvents` (`ACTIVITY_RESUMED` / `ACTIVITY_PAUSED`) | `PACKAGE_USAGE_STATS` | Requires user to grant Usage Access in Android Settings |
| **Session count, avg duration, longest session, open/close times** | Fully feasible | Derive sessions from `UsageEvents` stream | `PACKAGE_USAGE_STATS` | Screen-off / quick app-switch edge cases require debouncing |
| **Reels-specific usage time** | Experimental | `AccessibilityService` view inspection and/or `MediaSessionManager` | `BIND_ACCESSIBILITY_SERVICE` (optional) | `InstagramMainActivity` hosts all tabs; Play Store policy restricts `AccessibilityService` |
| **Daily/session/weekday-weekend limits & reminders** | Fully feasible | Local Room DB + `WorkManager` / foreground monitor + `NotificationManager` | `PACKAGE_USAGE_STATS`, `POST_NOTIFICATIONS` | Accuracy depends on polling/event cadence |
| **Warning overlays & break reminders** | Partially feasible | `SYSTEM_ALERT_WINDOW` overlay or full-screen break Activity | `SYSTEM_ALERT_WINDOW` | Soft enforcement only; user can dismiss unless device-managed |
| **Hard OS-level blocking of Instagram** | Not feasible through supported interfaces | None for standard consumer apps | Device Owner / MDM (not for consumer Play apps) | Consumer apps cannot hard-block other apps |
| **Local-only analytics dashboard & CSV/JSON export** | Fully feasible | Jetpack Compose + Room + Android Storage Access Framework | None (or `POST_NOTIFICATIONS`) | Data stays on-device |
