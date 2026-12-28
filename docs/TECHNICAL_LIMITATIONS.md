# Technical Limitations

1. **No Universal Pre-Launch Interception:** `UsageStatsManager` / `UsageEvents` detects when a target app enters the foreground *after* launch. A guaranteed pre-launch 15-second pause works reliably when launching from PebblePause (or its shortcuts), while direct home-screen launches are handled via post-launch reminders/notifications.
2. **No Reels-Only Breakdown via `UsageStatsManager`:** As established in our static APK research (`InstagramMainActivity` hosts multiple tabs in one Activity), `UsageEvents` measures total `com.instagram.android` foreground time, not Reels-only time.
3. **No Hard OS-Level App Blocking:** Standard consumer Android apps cannot forcibly terminate or permanently lock other apps without Device Owner / MDM privileges. Interventions are transparent, dismissible, and voluntary.
4. **No `QUERY_ALL_PACKAGES` Broad Access:** App discovery uses `PackageManager.queryIntentActivities` with `Intent.ACTION_MAIN` + `Intent.CATEGORY_LAUNCHER` (and `<queries>` intent declaration in `AndroidManifest.xml`), avoiding broad `QUERY_ALL_PACKAGES` permission.
5. **No `AccessibilityService` or `SYSTEM_ALERT_WINDOW` as Foundational Dependencies:** Core tracking and reminders work with `PACKAGE_USAGE_STATS` and `POST_NOTIFICATIONS` only.
