# Proof of Concept (PoC) Plan

Before building the full application, run these 5 focused experiments on a physical Android device (Android 13+) with `com.instagram.android` installed.

---

## Experiment 1: `UsageStatsManager` & `UsageEvents` Session Accuracy
- **Objective:** Verify that `UsageEvents` accurately captures `com.instagram.android` open/close times, session counts, and total foreground duration.
- **Setup:** Grant `PACKAGE_USAGE_STATS` to a minimal test app.
- **Procedure:** Open Instagram, scroll Feed/Reels for 3 minutes, switch to another app for 30 seconds, return for 2 minutes, then lock screen. Query `UsageEvents` and compute sessions.
- **Expected Results:** Two distinct `ACTIVITY_RESUMED` → `ACTIVITY_PAUSED` intervals (~3m and ~2m).
- **Success Criteria:** Total measured time within ±5 seconds of stopwatch time; session count = 2.
- **Failure Criteria:** Missing events or >15s drift.

## Experiment 2: `MediaSessionManager` Reels Playback Detection
- **Objective:** Test whether Instagram publishes `MediaSession` / `PlaybackStateCompat` updates distinguishable for Reels vs. Stories/Feed.
- **Setup:** Grant `NotificationListenerService` (required for `MediaSessionManager.getActiveSessions()`).
- **Procedure:** Play a Reel, pause it, play a Story, and scroll Feed video while logging `MediaController.getPlaybackState()` and `getMetadata()`.
- **Expected Results:** Determine if `com.instagram.android` exposes an active `MediaSession` and whether metadata differentiates Reels.
- **Success Criteria:** Consistent `PLAYING`/`PAUSED` state transitions with Reels-specific metadata.
- **Failure Criteria:** No `MediaSession` exposed, or identical metadata across Reels/Stories/Feed.

## Experiment 3: `AccessibilityService` Reels Viewer Detection
- **Objective:** Test whether `AccessibilityService` can reliably detect when the user is on the Reels tab inside `InstagramMainActivity`.
- **Setup:** Minimal `AccessibilityService` inspecting `AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED` for `com.instagram.android`.
- **Procedure:** Navigate between Home Feed, Search, Reels tab, DMs, and Profile; log root node view IDs / content descriptions.
- **Expected Results:** Presence of Reels-specific view IDs or content descriptions when Reels is active.
- **Success Criteria:** ≥95% detection accuracy across 20 tab switches with negligible UI lag.
- **Failure Criteria:** View IDs are obfuscated/missing or indistinguishable from Feed.

## Experiment 4: Usage-Limit Warning & Break Overlay
- **Objective:** Validate `SYSTEM_ALERT_WINDOW` overlay and full-screen break Activity behavior while `com.instagram.android` is in the foreground.
- **Setup:** Grant `SYSTEM_ALERT_WINDOW` and `POST_NOTIFICATIONS`.
- **Procedure:** Trigger a 60-second limit while scrolling Reels; display a break overlay with "Take a Break" and "Extend 5m" buttons.
- **Expected Results:** Overlay renders cleanly over Instagram without crashing or being blocked by Android 13+ background launch restrictions.
- **Success Criteria:** Overlay appears within 2 seconds of limit breach and responds to user input.
- **Failure Criteria:** OS blocks overlay or Instagram's fullscreen mode hides it.

## Experiment 5: Instagram WebView Compatibility (Optional / Baseline Check)
- **Objective:** Verify whether `https://www.instagram.com/reels/` in Android `WebView` supports login, continuous scrolling, and playback.
- **Setup:** Minimal `WebView` activity with JavaScript and DOM storage enabled.
- **Procedure:** Log in, open `/reels/`, scroll 10 Reels, test like/save buttons.
- **Expected Results:** Functional but noticeably slower than native `HeroPlayer`; potential login/captcha prompts.
- **Success Criteria:** Smooth playback and persistent session across app restarts.
- **Failure Criteria:** Broken playback, blocked login, or unusable scrolling UX.
