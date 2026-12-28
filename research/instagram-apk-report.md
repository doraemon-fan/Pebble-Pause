# Instagram Android APK Analysis Report

**Target Artifact:** `D:\Codes\Instagram-Research\com.instagram.android-v460.0.0.45.74_386614108-Android_8.0.apk`  
**File Size:** `189,628,189` bytes  
**SHA-256:** `5d66dc66e8d273cd377716312c85083995ec6f47072b897ef3f930896eec152e`  
**Analysis Engine:** REA (`jadx-headless-mcp` v0.8.0, `rea-jadx-bridge` v12, Java 25.0.1, 8192 MiB heap)  
**Scope & Constraints:** Static inspection only. The APK was not modified or executed, and no credentials, authentication, or access-control bypasses were investigated.

---

## 1. Package Identity, Versioning, and SDK Requirements

Observed via `inspect_android_package` (`ev_7715210d0dda42167ccedabcb21cc248b8582f177c87a0ae16dd6244a4a74ba2` / `ev_1113d8efaed40a65e7c67d9a67b5e6f9be555bea8247cba96f180ef3413d28e2`):

| Property | Value |
| --- | --- |
| **Package Name** | `com.instagram.android` |
| **Version Name** | `460.0.0.45.74` |
| **Version Code** | `386614108` |
| **Min SDK** | `26` (Android 8.0) |
| **Target SDK** | `37` |
| **Class Count** | `217,401` |
| **Resource Count** | `23,972` |
| **Manifest Size** | `316,332` code units |

### APK Signing Posture
Observed via `inspect_apk_signature` (`ev_48513304a4f4b01c3fea4fb176a96edc475b9e795994ffe0a794e65808471312`):
- **Schemes Present:** `v1` (1 signer) and `v2` (1 signer); `v3` and `v3.1` are not present.
- **Signer Certificate SHA-256:** `5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305` (consistent across v1 and v2).
- **Note:** Static structural inspection only; cryptographic signature verification was not performed.

---

## 2. Declared Permissions

`inspect_android_package` reported **83** declared permissions in `AndroidManifest.xml`, grouped below by functional area:

- **Network & Connectivity:** `INTERNET`, `ACCESS_NETWORK_STATE`, `CHANGE_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`, `ACCESS_LOCAL_NETWORK`, `NEARBY_WIFI_DEVICES`, `BLUETOOTH`, `BLUETOOTH_ADMIN`, `BLUETOOTH_CONNECT`, `NFC`
- **Camera, Audio & Media:** `CAMERA`, `RECORD_AUDIO`, `MODIFY_AUDIO_SETTINGS`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED`, `ACCESS_MEDIA_LOCATION`, `MEDIA_PROJECTION`, `CAPTURE_VIDEO_OUTPUT`, `DETECT_SCREEN_CAPTURE`, `DETECT_SCREEN_RECORDING`
- **Foreground Services:** `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `FOREGROUND_SERVICE_CAMERA`, `FOREGROUND_SERVICE_MICROPHONE`, `FOREGROUND_SERVICE_LOCATION`, `FOREGROUND_SERVICE_DATA_SYNC`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`, `FOREGROUND_SERVICE_PHONE_CALL`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`
- **Location, Contacts & Phone:** `ACCESS_FINE_LOCATION`, `READ_CONTACTS`, `READ_PROFILE`, `WRITE_CALENDAR`, `READ_PHONE_STATE`, `READ_PHONE_NUMBERS`, `READ_BASIC_PHONE_STATE`, `ANSWER_PHONE_CALLS`, `READ_CALL_LOG`, `CALL_PHONE`, `MANAGE_OWN_CALLS`
- **Accounts, Biometrics & Credentials:** `AUTHENTICATE_ACCOUNTS`, `MANAGE_ACCOUNTS`, `GET_ACCOUNTS`, `USE_CREDENTIALS`, `USE_BIOMETRIC`, `USE_FINGERPRINT`, `CREDENTIAL_MANAGER_SET_ALLOWED_PROVIDERS`
- **Notifications, System & Launcher:** `POST_NOTIFICATIONS`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `USE_FULL_SCREEN_INTENT`, `com.google.android.c2dm.permission.RECEIVE`, `com.amazon.device.messaging.permission.RECEIVE`, `.permission.RECEIVE_ADM_MESSAGE`, `INSTALL_SHORTCUT`, `UNINSTALL_SHORTCUT`, `UPDATE_APP_BADGE`, plus OEM launcher badge/shortcut permissions (HTC, Huawei, Samsung, Sony, Motorola, Oplus)
- **Ads, Billing & Meta/Instagram Internal:** `com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_AD_ID`, `com.android.vending.BILLING`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `com.instagram.direct.permission.PROTECTED_DEEPLINKING`, `com.instagram.direct.permission.DIRECT_APP_THREAD_STORE_SERVICE`, `com.instagram.android.permission.CROSS_PROCESS_BROADCAST_MANAGER`, `com.instagram.android.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, `com.facebook.services.identity.FEO2`, `com.facebook.katana.provider.ACCESS`, `com.facebook.appmanager.KNOWN_SIGNED_API_ACCESS`

---

## 3. Major Application Components

From `inspect_android_package` (`components` summary, `status: partial` due to the 512-declaration inventory cap):

| Component Type | Count |
| --- | --- |
| `activity` | 429 |
| `activity-alias` | 20 |
| `service` | 31 |
| `receiver` | 10 |
| `provider` | 22 |
| **Total (capped)** | **512** |

- **Exported posture:** `60` `exported=true`, `444` `exported=false`, `8` `unknown`.
- **Primary Entry / Shell Activity:** `com.instagram.mainactivity.InstagramMainActivity` (inspected via `inspect_android_class`, `ev_2e0202bdee3d2abf2dcf8fe4cc56dbac466072b07ab20ee43b3c5ac01a9f5d3f`: `184` methods, `90` fields, `1` constructor).

---

## 4. Classes and Resources Overview

- **Total Classes:** `217,401` top-level/parsed classes in DEX metadata.
- **Total Resources:** `23,972` resources.
- **Package Organization:**
  - `com.instagram.*` — core Instagram app features (main activity, clips/reels config, save/collections, UI widgets, media actions, comments).
  - `instagram.features.*` — modularized feature packages (e.g., `instagram.features.clips.*`, `instagram.features.creation.*`).
  - `com.facebook.*` — shared Meta infrastructure (e.g., `com.facebook.video.heroplayer.*`, `com.facebook.mobileboost.*`, `CustomTabMainActivity`).
  - `androidx.*` — AndroidX / Jetpack libraries (including `androidx.media3.exoplayer.ExoPlayer`).

---

## 5. Reels Interface & Video Playback Architecture

### Reels (Clips) Interface
Observed via `search_android_classes` (`query: "ClipsViewer"`, `ev_92174e4ee1bb974b792f247c443c75964f3250250bc38cc31935328fb8be3431`):
- **Configuration & Intents (`com.instagram.clips.intf.*`):**
  - `ClipsViewerConfig`
  - `ClipsViewerSource`
  - `ClipsViewerDirectData`, `ClipsViewerDirectReshareOptions`
  - `ClipsViewerPrimeOptions`
  - `ClipsViewerSearchLoggingContext`
- **Viewer UI (`instagram.features.clips.viewer.*`):**
  - `instagram.features.clips.viewer.actionbar.ClipsViewerActionBar` (inspected via `inspect_android_class`, `ev_202cc25d5c63c718f7b096a03cee48d32241070b6994d09b3c72d16e2a06476c`: `55` methods, `38` fields, `4` constructors)
  - `instagram.features.clips.viewer.navigationbar.ClipsViewerNavigationBar`
- **Performance / Preloading:**
  - `com.facebook.mobileboost.boosters.instagram.classpreload.ClipsViewerOpenNavClassPreloader`
  - `instagram.features.clips.impl.ClipsViewerOnCreateClassPreloader`

### Video Playback Stack
Observed via `search_android_classes` (`query: "HeroPlayer"`, `ev_f4fc343d23eec111ddc4bbf7bd1458ca34aedd4ce74eb926db1d4562b573f4f5`; `query: "ExoPlayer"`, `ev_acfccba78b4debb111836a9f5006ecfc5c263ece7caefb5b8ec261c20011ec99`):
- **HeroPlayer (`com.facebook.video.heroplayer.*`):** Meta's video playback layer, including `HeroPlayerSetting`, `HeroExoPlayer2InitHelper`, and `HeroExoPlayer2EventListener`.
- **Media3 ExoPlayer (`androidx.media3.exoplayer.ExoPlayer`):** Underlying playback engine wrapped/integrated by HeroPlayer (`heroexoplayer2`).

---

## 6. Navigation, Likes, and Saved-Content UI Structures

- **Navigation & Tab Bar:**
  - `com.instagram.mainactivity.InstagramMainActivity` (contains tab-button creation helpers such as `InstagramMainActivity$beginCreateTabButtons$tabViews$1$1` and `InstagramMainActivity$createTabButtons$1$1$1`, observed in `ev_3c199bb39a3f24c3e7c244d787a6c8645603d46c9716321f3ed6f257ed4e34bb`).
  - `com.instagram.ui.tabbar.MainTabUtil$bindFloatingTabBarContentInset$1$1`
  - `com.instagram.ui.widget.fixedtabbar.FixedTabBar` and `FixedTabBarIndicator`
  - `instagram.features.clips.viewer.navigationbar.ClipsViewerNavigationBar`
- **Likes UI & Actions:**
  - `com.instagram.ui.mediaactions.LikeActionView` (inspected via `inspect_android_class`, `ev_4cc2878a0b9a18c95dafe8312170b6f3eb68f070f97eb0006a9fa3b473cd8b7c`: `14` methods, `6` fields, including `setUpCustomLikesAnimation`, `onAnimationStart`, `onAnimationEnd`, `onMeasure`, and `UserSession` binding).
  - `com.instagram.comments.mvvm.data.network.LikeActionNetworkRequestsKt`
- **Saved-Content & Collections:**
  - `com.instagram.save.model.SavedCollection`
  - `com.instagram.save.common.data.SavedCollectionNewMediaStore`
  - `com.instagram.save.storysticker.data.ApiSavedCollectionStoryStickerCollectionsFetcher`, `ApiSavedCollectionStoryStickerPostsFetcher`, `SavedCollectionStoryStickerFetchersKt`

---

## 7. Evidence Index

| Operation | Evidence ID |
| --- | --- |
| `inspect_apk_signature` | `ev_48513304a4f4b01c3fea4fb176a96edc475b9e795994ffe0a794e65808471312` |
| `inspect_android_package` | `ev_7715210d0dda42167ccedabcb21cc248b8582f177c87a0ae16dd6244a4a74ba2` (`ev_1113d8efaed40a65e7c67d9a67b5e6f9be555bea8247cba96f180ef3413d28e2`) |
| `search_android_classes` (`MainActivity`) | `ev_3c199bb39a3f24c3e7c244d787a6c8645603d46c9716321f3ed6f257ed4e34bb` |
| `search_android_classes` (`ClipsViewer`) | `ev_92174e4ee1bb974b792f247c443c75964f3250250bc38cc31935328fb8be3431` |
| `search_android_classes` (`HeroPlayer`) | `ev_f4fc343d23eec111ddc4bbf7bd1458ca34aedd4ce74eb926db1d4562b573f4f5` |
| `search_android_classes` (`ExoPlayer`) | `ev_acfccba78b4debb111836a9f5006ecfc5c263ece7caefb5b8ec261c20011ec99` |
| `search_android_classes` (`SavedCollection`) | `ev_f90c42dabd76d73d506af3a4a5f4fa7c694ce7576b57031aea11d4dfe009772a` |
| `search_android_classes` (`LikeAction`) | `ev_b5787e3ecf1ac3561be4b06d4dc43275081ff948f161dd4039e0d269e57c9c58` |
| `search_android_classes` (`TabBar`) | `ev_f0bb88eba63b8a49c869296a9b1fa82bf285a35f2a0c0fe95a7058a549750c93` |
| `inspect_android_class` (`InstagramMainActivity`) | `ev_2e0202bdee3d2abf2dcf8fe4cc56dbac466072b07ab20ee43b3c5ac01a9f5d3f` |
| `inspect_android_class` (`ClipsViewerActionBar`) | `ev_202cc25d5c63c718f7b096a03cee48d32241070b6994d09b3c72d16e2a06476c` |
| `inspect_android_class` (`LikeActionView`) | `ev_4cc2878a0b9a18c95dafe8312170b6f3eb68f070f97eb0006a9fa3b473cd8b7c` |
