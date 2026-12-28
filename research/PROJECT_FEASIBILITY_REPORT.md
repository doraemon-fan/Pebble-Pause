# Project Feasibility Report: Instagram + Digital Wellbeing Android App

**Date:** 2026-12-28  
**Target Platform:** Android (minSdk 26+ recommended, aligning with modern Android `UsageStatsManager` and notification channels)  
**Reference APK Analyzed:** `com.instagram.android` v`460.0.0.45.74` (`386614108`, SHA-256 `5d66dc66e8d273cd377716312c85083995ec6f47072b897ef3f930896eec152e`)

---

## 1. Executive Summary & Final Decision

1. **Can we build the exact application described, including the actual Instagram Reels recommendation feed inside our own app?**  
   **No.** Through supported, legitimate interfaces, an independent Android application cannot host Instagram's personalized Reels recommendation feed, recommendation algorithm, or native likes/comments/saves inside its own UI. **Verified:** Meta's official Instagram Platform / Graph API does not expose any endpoint for personalized consumer feeds or algorithmic Reels recommendations.

2. **What is the closest legitimate implementation that preserves as much of the desired experience as possible?**  
   **Option B (Companion Digital Wellbeing App + Official Instagram App) or Option D (Hybrid Companion with Optional WebView/Deep-Link Launch).** The wellbeing app runs locally on-device, tracks `com.instagram.android` foreground usage via `UsageStatsManager` / `UsageEvents`, launches the official Instagram app (preserving the user's real account, Reels algorithm, likes, comments, and saves), and overlays reminders/break prompts when configured limits are reached.

3. **What should we build first to validate the riskiest technical assumptions before investing in full development?**  
   Build a **4-part Proof of Concept (PoC)** (detailed in [PROOF_OF_CONCEPT_PLAN.md](file:///d:/Codes/Instagram-Research/research/PROOF_OF_CONCEPT_PLAN.md)) testing: (1) `UsageStatsManager` / `UsageEvents` session accuracy, (2) `MediaSessionManager` Reels playback detection, (3) `AccessibilityService` Reels-viewer detection, and (4) `SYSTEM_ALERT_WINDOW` / full-screen break reminder behavior.

---

## 2. Explicit Answers to All 24 Feasibility Questions

### Instagram Experience (Questions 1–7)

1. **Can an independent Android application display my actual personalized Instagram Reels feed?**  
   **Unsupported/impossible** via official APIs. **Verified:** The Instagram Graph API only supports managing *owned* Business/Creator accounts (publishing, insights, comment moderation, hashtag/mention queries) and provides no personalized consumer feed endpoint.
2. **Can it use my existing account and preserve Instagram's recommendation algorithm?**  
   **Unsupported/impossible** inside a custom native UI. Only the official Instagram app (or an authenticated Instagram web session) has access to the proprietary recommendation engine.
3. **Can it provide continuous Reels scrolling and playback?**  
   **Unsupported/impossible** via official APIs. **Experimentally verifiable** in an Android `WebView` loading `instagram.com/reels/`, though WebView playback/scrolling fidelity and session persistence are inferior to the native app.
4. **Can users like, comment, share, and save content?**  
   **Unsupported/impossible** for arbitrary feed items via official APIs (Graph API comment moderation applies only to owned media). Inside the official Instagram app, all of these work natively.
5. **Can all of this happen inside our application without launching the official Instagram app?**  
   **No** for a native, policy-compliant implementation. Static APK analysis (`ClipsViewerConfig`, `HeroPlayerSetting`, `LikeActionView`, `SavedCollectionNewMediaStore`) confirms these are internal, obfuscated (`X.*`) components of `com.instagram.android` and cannot be imported or reused.
6. **If not, what is the closest legitimate alternative?**  
   A **companion Digital Wellbeing app** that launches the official Instagram app (via Android `Intent` / deep link), monitors foreground usage with `UsageStatsManager` / `UsageEvents`, and delivers configurable warnings and break overlays.
7. **Is a WebView approach practical, supported, and sufficiently functional?**  
   **Partially feasible / Experimental.** Loading `https://www.instagram.com/reels/` in `WebView` is technically possible, but carries **high maintenance and policy risk**: Meta can change web DOM/auth flows at any time, `WebView` lacks the native `HeroPlayer` + `ExoPlayer` preloading pipeline, and Google Play / Meta Terms of Service restrict wrapping third-party services without authorization.

### Usage Tracking (Questions 8–13)

8. **Can we reliably measure total Instagram foreground time?**  
   **Verified: Yes.** Using Android's `UsageStatsManager` and `UsageEvents` (`ACTIVITY_RESUMED` / `ACTIVITY_PAUSED` for `com.instagram.android`) with `PACKAGE_USAGE_STATS` granted by the user.
9. **Can we distinguish Reels viewing time from Feed, Stories, DMs, and Profile usage?**  
   **Not via `UsageStatsManager` alone.** **Verified:** Static APK analysis shows `com.instagram.mainactivity.InstagramMainActivity` hosts multiple tabs (Feed, Reels, Profile, etc.) inside a single Activity, so `UsageEvents` only reports `com.instagram.android` / `InstagramMainActivity`.
10. **Can `MediaSessionManager` identify Reels playback?**  
    **Experimentally verifiable.** `android.support.v4.media.session.PlaybackStateCompat` is present in the APK, but whether Instagram publishes active `MediaSession` metadata/state specifically for Reels (vs. Stories or Feed videos) must be tested on a real device.
11. **Can `AccessibilityService` reliably identify the Reels viewer?**  
    **Experimentally verifiable.** An `AccessibilityService` can inspect window content/view IDs when `com.instagram.android` is in the foreground, but **Verified policy constraint:** Google Play prohibits digital wellbeing apps from setting `isAccessibilityTool="true"` and requires prominent in-app disclosure, affirmative consent, and a Play Console declaration.
12. **What happens when Instagram changes its UI or Android updates?**  
    **Inferred:** `UsageStatsManager` foreground tracking remains stable across Instagram UI updates. `AccessibilityService` view-ID heuristics are fragile and may break whenever Instagram updates its UI (`ClipsViewer*` layout changes) or Android tightens background/accessibility restrictions.
13. **Can we combine multiple tracking methods to improve accuracy?**  
    **Inferred: Yes.** Combining `UsageStatsManager` (authoritative baseline for total foreground time) with optional `MediaSessionManager` / `AccessibilityService` signals (when enabled) provides a resilient, layered model.

### Limits and Enforcement (Questions 14–19)

14. **Can we detect when a user exceeds a configured usage limit?**  
    **Verified: Yes.** By polling `UsageEvents` or running a foreground-aware monitor when `com.instagram.android` is active.
15. **Can we show warnings while Instagram is being used?**  
    **Verified: Yes.** Via high-priority notifications, `SYSTEM_ALERT_WINDOW` overlays (with user permission), or launching a full-screen break Activity.
16. **Can we enforce a break or prevent further use using permitted Android APIs?**  
    **Partially feasible.** Android permits **soft enforcement** (full-screen break Activity, overlay reminders, `AccessibilityService` global back/home actions if consented). **Hard OS-level blocking** of another app without Device Owner/MDM or system privileges is **unsupported**.
17. **Which permissions are required?**  
    - `PACKAGE_USAGE_STATS` (Settings > Usage Access) — core tracking.
    - `POST_NOTIFICATIONS` (Android 13+) — reminders and limit alerts.
    - `SYSTEM_ALERT_WINDOW` (optional) — floating timer / break overlay.
    - `BIND_ACCESSIBILITY_SERVICE` (optional, high-friction) — Reels-specific detection / soft back-to-home enforcement.
    - `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` (or `WorkManager` + `UsageStatsManager` polling) — reliable monitoring.
18. **What restrictions apply to `AccessibilityService` and background execution?**  
    **Verified:** Google Play restricts `isAccessibilityTool="true"` to disability-focused apps; wellbeing apps must pass Play Console review with prominent in-app disclosure. Android 12+ restricts background Activity launches (requiring `SYSTEM_ALERT_WINDOW` or full-screen intent/notification) and OEMs aggressively kill background services unless using a visible foreground service or `WorkManager`.
19. **Can the application remain reliable without excessive battery consumption?**  
    **Inferred: Yes**, if it avoids continuous tight polling—e.g., querying `UsageStatsManager` on screen-on/unlock events or moderate intervals rather than running heavy background loops.

### Overall Product (Questions 20–24)

20. **Can this realistically be built as one Android application?**  
    **Partially.** You can build one Android app that provides the complete Digital Wellbeing dashboard, limits, reminders, and analytics, and **launches** the official Instagram app—but it cannot **embed** the native Instagram Reels feed inside itself.
21. **Which features are fully achievable, partially achievable, or impossible through supported means?**  
    See [FEATURE_FEASIBILITY_MATRIX.md](file:///d:/Codes/Instagram-Research/research/FEATURE_FEASIBILITY_MATRIX.md).
22. **What are the biggest technical and policy risks?**  
    - **Policy:** Google Play `AccessibilityService` review rejection if disclosure/consent is incomplete; Meta ToS risk if attempting `WebView` wrapping or private APIs.
    - **Technical:** `InstagramMainActivity` multiplexing tabs (making Reels-only time hard to isolate); OEM battery optimization killing background monitors.
23. **What architecture would you recommend?**  
    **Option B (Companion Digital Wellbeing App + Official Instagram App)**, with an optional experimental Reels-detection plugin. See [ARCHITECTURE_RECOMMENDATION.md](file:///d:/Codes/Instagram-Research/research/ARCHITECTURE_RECOMMENDATION.md).
24. **What compromises would be necessary to deliver a usable first version?**  
    - Launch the official Instagram app instead of embedding Reels inside our app.
    - Track **total Instagram foreground time** in v1 (proven reliable) rather than promising exact Reels-only time before PoC validation.
    - Use **soft enforcement** (break overlays/reminders) rather than hard OS-level app blocking.

---

## 3. Architecture Options Comparison

| Dimension | Option A: Fully Integrated Native App | Option B: Wellbeing Companion + Official Instagram App (Recommended) | Option C: WebView-Based Instagram Inside App | Option D: Hybrid (Companion + Optional WebView/Deep Links) |
| --- | --- | --- | --- | --- |
| **Feature Completeness** | Impossible via supported APIs | High for wellbeing; 100% native for Instagram | Medium (web UI lacks native polish) | High |
| **Technical Feasibility** | **Unsupported/impossible** | **Verified / High** | **Experimental** | **Partially feasible** |
| **Account & Reels Algo** | N/A | **100% preserved** (official app) | Preserved if web login works | 100% preserved via official app |
| **User Experience** | N/A | Smooth (1-tap launch + overlay) | Degraded scrolling/playback | Mixed |
| **Permissions** | N/A | `PACKAGE_USAGE_STATS`, `POST_NOTIFICATIONS`, optional `SYSTEM_ALERT_WINDOW` | Minimal | Same as Option B |
| **Policy & ToS Compliance** | Violates Meta ToS / impossible | **Fully compliant** (if `AccessibilityService` is optional/disclosed) | **High ToS/Play risk** | Medium risk (WebView) |
| **Maintenance** | N/A | **Low** (OS APIs) | **High** (Instagram web changes) | Medium |
| **Implementation Complexity** | N/A | **Low–Medium** | Medium | High |
