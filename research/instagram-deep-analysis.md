# Phase 2: Deep Instagram Architecture Research

**Target Artifact:** `D:\Codes\Instagram-Research\com.instagram.android-v460.0.0.45.74_386614108-Android_8.0.apk` (`com.instagram.android` v`460.0.0.45.74`, `386614108`)  
**SHA-256:** `5d66dc66e8d273cd377716312c85083995ec6f47072b897ef3f930896eec152e`  
**Analysis Engine:** REA (`jadx-headless-mcp` v0.8.0, `rea-jadx-bridge` v12)  
**Scope:** Static architecture analysis only. No APK modification, execution, credential extraction, or private protocol reproduction was performed.

---

## 1. Component Relationship Diagrams

### 1.1 High-Level Shell, Reels, and Playback Architecture
```mermaid
flowchart TD
    Main["InstagramMainActivity\n(Shell & Tab Navigation)"] --> TabUtil["MainTabUtil / FixedTabBar"]
    Main --> ClipsConfig["ClipsViewerConfig & ClipsViewerSource\n(Viewer Configuration & Entry Source)"]
    ClipsConfig --> ClipsNav["ClipsViewerNavigationBar\n(Reels Top Navigation)"]
    ClipsConfig --> ClipsAction["ClipsViewerActionBar\n(Reels Side/Bottom Actions)"]
    ClipsAction --> LikeView["LikeActionView\n(Like Animation & State)"]
    ClipsAction --> SaveStore["SavedCollectionNewMediaStore\n(Saved Media Persistence)"]
    ClipsConfig --> HeroInit["HeroExoPlayer2InitHelper\n(Player Lifecycle & Init)"]
    HeroInit --> HeroSetting["HeroPlayerSetting\n(Playback Config)"]
    HeroInit --> Exo["androidx.media3.exoplayer.ExoPlayer\n(Media3 Playback Engine)"]
    Exo --> HeroListener["HeroExoPlayer2EventListener\n(Playback Events)"]
    HeroListener --> AutoplayState["AutoplayPlaybackState /\nPlaybackStateCompat"]
```

### 1.2 Likes & Saved-Content Flow
```mermaid
flowchart LR
    ActionBar["ClipsViewerActionBar"] --> LikeView["LikeActionView\n(UserSession + Custom Animation)"]
    LikeView --> LikeNet["LikeActionNetworkRequestsKt"]
    ActionBar --> SaveStore["SavedCollectionNewMediaStore"]
    SaveStore --> SaveModel["SavedCollection"]
```

---

## 2. Relevant Class Names & Responsibilities

### Investigation A: Reels (Clips) Architecture
- **Configuration & Entry:**
  - `com.instagram.clips.intf.ClipsViewerConfig` (`246` fields, `13` methods) — holds configuration parameters passed when launching the Reels viewer.
  - `com.instagram.clips.intf.ClipsViewerSource` (`214` fields, `31` methods) — enumerates/models the entry surface/source of the Reels session.
  - `com.instagram.clips.intf.ClipsViewerDirectData`, `ClipsViewerDirectReshareOptions`, `ClipsViewerPrimeOptions`, `ClipsViewerSearchLoggingContext` — specialized configuration/logging context models.
- **UI & Navigation:**
  - `instagram.features.clips.viewer.navigationbar.ClipsViewerNavigationBar` — manages top-level navigation chrome inside the Reels viewer.
  - `instagram.features.clips.viewer.actionbar.ClipsViewerActionBar` (`55` methods, `38` fields) — manages interactive action controls (likes, comments, share, save/more).
  - `com.instagram.mainactivity.InstagramMainActivity` (`184` methods, `90` fields) + `com.instagram.ui.tabbar.MainTabUtil` / `FixedTabBar` — host shell and bottom tab navigation.
- **Preloading & Lifecycle:**
  - `com.facebook.mobileboost.boosters.instagram.classpreload.ClipsViewerOpenNavClassPreloader` and `instagram.features.clips.impl.ClipsViewerOnCreateClassPreloader` — class preloading hooks for viewer startup.
- **Playback-State Exposure:**
  - `com.instagram.autoplay.models.AutoplayPlaybackState` — application-level autoplay playback state model.
  - `android.support.v4.media.session.PlaybackStateCompat` — Android MediaSession playback state representation.

### Investigation B: Video Playback (HeroPlayer & ExoPlayer)
- **Component Responsibilities:**
  - `com.facebook.video.heroplayer.setting.HeroPlayerSetting` — centralized configuration for Meta's HeroPlayer stack.
  - `com.facebook.video.heroplayer.service.heroexoplayer2.HeroExoPlayer2InitHelper` — initializes and manages `ExoPlayer` instances within the HeroPlayer service layer.
  - `androidx.media3.exoplayer.ExoPlayer` — underlying AndroidX Media3 playback engine.
- **Playback Event Interfaces:**
  - `com.facebook.video.heroplayer.service.heroexoplayer2.HeroExoPlayer2EventListener` — bridges `ExoPlayer` playback events into HeroPlayer's event/telemetry pipeline.

### Investigation C: Likes & Saves
- **Likes:**
  - `com.instagram.ui.mediaactions.LikeActionView` (`14` methods, `6` fields) — custom view handling like animations (`setUpCustomLikesAnimation`, `onAnimationStart`, `onAnimationEnd`) and bound to `com.instagram.common.session.UserSession`.
  - `com.instagram.comments.mvvm.data.network.LikeActionNetworkRequestsKt` — network request layer for comment/media like actions.
- **Saves:**
  - `com.instagram.save.model.SavedCollection` — data model representing a user's saved collection.
  - `com.instagram.save.common.data.SavedCollectionNewMediaStore` (`2` methods, `1` field) — session-scoped store (`<init>(UserSession)`) for persisting/updating saved media in collections.

---

## 3. Evidence Index

| Investigation | Finding | Evidence ID |
| --- | --- | --- |
| Package & Counts | `com.instagram.android` v`460.0.0.45.74`, `217,401` classes | `ev_7715210d0dda42167ccedabcb21cc248b8582f177c87a0ae16dd6244a4a74ba2` |
| Reels Config | `ClipsViewerConfig` (`246` fields, `13` methods) | `ev_8528dc8f5c1e29b218413bede738bfde6cd2792c81c32ac275cbabc724064df1` |
| Reels Source | `ClipsViewerSource` (`214` fields, `31` methods) | `ev_fb0115fc84a1456362d7ee4c4ff84859bb855136a498344602c670a738215474` |
| Reels Action Bar | `ClipsViewerActionBar` (`55` methods, `38` fields) | `ev_202cc25d5c63c718f7b096a03cee48d32241070b6994d09b3c72d16e2a06476c` |
| Main Shell | `InstagramMainActivity` (`184` methods, `90` fields) | `ev_2e0202bdee3d2abf2dcf8fe4cc56dbac466072b07ab20ee43b3c5ac01a9f5d3f` |
| HeroPlayer & ExoPlayer | `HeroPlayerSetting`, `HeroExoPlayer2InitHelper`, `HeroExoPlayer2EventListener`, `ExoPlayer` | `ev_f4fc343d23eec111ddc4bbf7bd1458ca34aedd4ce74eb926db1d4562b573f4f5`, `ev_acfccba78b4debb111836a9f5006ecfc5c263ece7caefb5b8ec261c20011ec99` |
| Playback State | `PlaybackStateCompat`, `AutoplayPlaybackState` | `ev_e9dab5e7145d575dda17c972705bb51b7a3738f72747129704467304223916da` |
| Likes | `LikeActionView` (`14` methods, `6` fields) | `ev_4cc2878a0b9a18c95dafe8312170b6f3eb68f070f97eb0006a9fa3b473cd8b7c` |
| Saves | `SavedCollectionNewMediaStore` (`2` methods, `1` field) | `ev_084330acf490f75119d68e7ef63c4a7e6789193e3c3ace97cadc859f8b1652e` |

---

## 4. Confidence Levels

- **High (Observed):** Class names, method/field counts, package structure, `ExoPlayer` + `HeroPlayer` presence, `ClipsViewer*` separation of config vs. UI, `LikeActionView`, and `SavedCollectionNewMediaStore` signatures.
- **Medium (Derived):** Exact runtime delegation between `ClipsViewerActionBar` and `LikeActionView` / `SavedCollectionNewMediaStore` (inferred from class responsibilities and `UserSession` dependencies, not traced through obfuscated `X.*` method bodies).

---

## 5. Investigation D: Usage Tracking Feasibility (Android Platform)

| Metric | Android Supported Facility | Feasibility | Proven vs. Assumption |
| --- | --- | --- | --- |
| **Instagram foreground time** | `UsageStatsManager` / `UsageEvents` (`ACTIVITY_RESUMED` / `ACTIVITY_PAUSED` for `com.instagram.android`) | **Directly Supported** | **Proven:** Android's `UsageStatsManager` tracks per-package foreground/background transitions when `PACKAGE_USAGE_STATS` is granted by the user. |
| **Reels viewing time vs. other Instagram activity** | `UsageStatsManager` alone | **Not Supported** | **Proven limitation:** `InstagramMainActivity` hosts multiple tabs (Feed, Reels, Profile, etc.) inside a single Activity, so `UsageEvents` only sees `com.instagram.android` / `InstagramMainActivity` without distinguishing tabs. |
| **Reels viewing time (in-app UI)** | `AccessibilityService` (inspecting window/view hierarchy for Reels-specific view IDs or `ClipsViewer*` containers) | **Conditionally Feasible** | **Assumption / Runtime-dependent:** Requires explicit user opt-in to Accessibility permissions and depends on runtime view IDs/hierarchy remaining stable across app updates. |
| **Active video playback state** | `MediaSessionManager` (`PlaybackStateCompat`) | **Conditionally Feasible** | **Assumption / Runtime-dependent:** `PlaybackStateCompat` is present in the APK, but whether Instagram publishes active MediaSession state for Reels vs. Stories/Feed requires runtime verification. |

---

## 6. Unknowns & Limitations

1. **Obfuscation (`X.*`):** Many internal types and method names in `LikeActionView`, `SavedCollectionNewMediaStore`, and `ClipsViewer*` are obfuscated (`X.0HLy`, `X.04YQ`, `X.0phD`), limiting static call-graph clarity without decompiling individual method bodies.
2. **Static-Only Scope:** No runtime execution, ADB/Frida tracing, or UI hierarchy dumping was performed; runtime view-tree structure and `MediaSession` publication remain unverified.
3. **Component Cap:** `inspect_android_package` capped manifest component enumeration at `512` declarations.

---

## 7. Recommendations for Our Independent Application

1. **Use `UsageStatsManager` as the primary, privacy-respecting baseline** for total `com.instagram.android` foreground time.
2. **Do not rely on `UsageEvents` alone** to separate Reels time from Feed/DM time, since `InstagramMainActivity` multiplexes tabs within one Activity.
3. **If Reels-specific timing is required**, design an optional, user-consented `AccessibilityService` module (or `MediaSessionManager` listener, if verified at runtime) and isolate its selectors so app updates don't break core tracking.
