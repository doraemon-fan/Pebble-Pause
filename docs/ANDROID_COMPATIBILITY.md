# Android Compatibility — Motorola moto pad 60 Pro & General Android

## Target Hardware Profile
- **Primary Device:** Motorola moto pad 60 Pro (12.7", 2944 × 1840, 16:10, up to 144 Hz, MediaTek Dimensity 8300, 8/12 GB RAM, Android 14+).
- **Secondary Targets:** Standard Android phones and smaller tablets (`minSdk 26`).

## Adaptive UI Strategy
- Uses `WindowSizeClass` / `currentWindowAdaptiveInfo()` and `NavigationSuiteScaffold`:
  - **Expanded / Medium width (tablet landscape & portrait):** `NavigationRail` / persistent navigation + multi-column grids (`maxWidth` constrained so cards never over-stretch).
  - **Compact width (phones / narrow split-screen):** `NavigationBar` (bottom navigation) + single-column layout.
- Respects `WindowInsets.safeDrawing` / system bars, dynamic font scaling, and ≥48dp touch targets.
- Runtime Android version checks (`Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU` for `POST_NOTIFICATIONS`, etc.) rather than hardcoded OS assumptions.

## Verification Status
- **Pending Physical Device:** Android SDK is not currently installed in this build environment and no `moto pad 60 Pro` is connected via ADB. All layout/orientation/split-screen checks are implemented using standard Jetpack Compose adaptive APIs and await physical verification on the tablet.
