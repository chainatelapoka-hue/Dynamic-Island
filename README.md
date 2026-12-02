# Dynamic Island for Android

[![Android CI](https://github.com/OWNER/REPO/actions/workflows/android.yml/badge.svg)](https://github.com/OWNER/REPO/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Min SDK](https://img.shields.io/badge/API-28%2B%20(Android%209%2B)-30D158)
![Offline Only](https://img.shields.io/badge/Network-Zero%20INTERNET%20Permission-black)

A fluid, cutout-aware Dynamic Island experience for Android built with Kotlin and Jetpack Compose. Designed for hardware punch-holes (center, left, or right), 100% offline with **zero `INTERNET` permission** — your notifications, clipboard items, calls, and preferences never leave your phone.

---

## Features

- **Cutout-Aware Capsule Engine**: Auto-detects camera punch-hole coordinates via `DisplayCutout`, with `Auto`, `Center`, `Left`, and `Right` anchor modes plus 1dp manual fine-tuning (`X`, `Y`, `Width`, `Height`, `Corner Curve`).
- **Live Calls & Configurable Quick Calls Dock**:
  - Incoming & ongoing Cellular + WhatsApp call banners with mute, speaker routing, answer, and hang-up controls.
  - Swipe gesture opens up to 5 favorite contacts; supports **Normal Phone Call**, **WhatsApp Voice**, or **WhatsApp Video** both globally and per contact (automatically falls back to Phone Dialer if WhatsApp isn't installed or `CALL_PHONE` isn't granted).
- **Interactive Double-Tap & Swipe Gestures**:
  - Configure idle **Double-Tap**, **Swipe Left**, **Swipe Right**, and **Long-Press (Hold)** actions independently.
  - Choose from Flashlight Toggle, **QR / Payment Scanner** (pick PhonePe, Google Pay, Paytm, BHIM, CRED, Amazon Pay, or **any installed QR/UPI app** on your device), Play/Pause Media, Focus Timer, Brightness & Volume Scrubber, Quick Calls, Drop Shelf, App Arc, or any custom app.
- **Media Player Capsule**: Live album art ambient glow/blur backdrop, waveform visualizer, seek scrubbing, track skip, and configurable paused-media auto-hide timeout.
- **Smart Notifications & OTP Copy**:
  - Conversation grouping, multi-account social handle cleanup, lockscreen privacy redaction, per-app blocklist, and inline quick replies with preset chips (`👍`, `OK`, `Busy`).
  - Automatic OTP extraction with one-tap copy and optional compact masking (`••••`).
- **Live Activities, Drop Shelf & Utilities**:
  - Turn-by-turn Maps navigation, active file upload/download rings, ride/delivery stage steppers, built-in Focus Timer with persistent countdown, Torch indicator, Bluetooth accessory battery popups, and a Brightness/Volume edge scrubber.
- **Settings Backup & Local Crash Logger**:
  - Export/Import full configuration JSON offline.
  - Uncaught exceptions are captured strictly on-device (`filesDir/last_crash.txt`) so you can inspect or share them only if you choose.

---

## Permissions Breakdown

| Permission | Required? | Why It's Used |
|---|---|---|
| **Display Over Other Apps** (`SYSTEM_ALERT_WINDOW`) | Required (unless Accessibility overlay used) | Renders the floating Island capsule around your front camera cutout. |
| **Notification Access** (`NotificationListenerService`) | Required | Reads media sessions, calls, live navigation/delivery updates, OTPs, and messages locally. |
| **Battery Optimization Exemption** | Recommended | Prevents aggressive OEM task killers from stopping the overlay in background. |
| **Accessibility Service** (`TYPE_ACCESSIBILITY_OVERLAY`) | Optional | Draws above the status bar scrim and detects Quick Settings / fullscreen video to auto-hide smoothly. |
| **Contacts & Phone Call** (`READ_CONTACTS`, `CALL_PHONE`) | Optional | Populates Quick Calls favorites and places direct calls (falls back to dialer without `CALL_PHONE`). |
| **Bluetooth Connect** (`BLUETOOTH_CONNECT`, Android 12+) | Optional | Displays headphone/earbud names and battery percentages when connected. |
| **Usage Access** (`PACKAGE_USAGE_STATS`) | Optional | Orders recent apps dynamically inside the App Arc switcher. |
| **Modify System Settings** (`WRITE_SETTINGS`) | Optional | Lets the built-in Edge Scrubber adjust screen brightness. |

> **Privacy Guarantee**: `AndroidManifest.xml` does **not** declare `android.permission.INTERNET`. The app has no analytics SDKs, no crash uploaders, and no servers.

---

## First-Time Sideload Guide (Android 13+ "Restricted Settings")

When installing an APK outside the Play Store on Android 13 or newer, **Notification Access** or **Accessibility Service** toggles may initially appear greyed out ("Restricted setting"):

1. Open your phone **Settings -> Apps -> Dynamic Island** (or tap **Open App Info** inside the in-app Setup Wizard).
2. Tap the **⋮** menu icon in the top-right corner.
3. Tap **Allow restricted settings** and confirm your screen lock.
4. Return to Dynamic Island and grant **Notification Access** / **Accessibility**.

---

## Keeping Dynamic Island Alive (OEM Battery Guide)

- **Xiaomi / Redmi / POCO (MIUI / HyperOS)**: App Info -> enable **Autostart**, set Battery Saver to **No restrictions**, and lock the app in Recents if needed.
- **Vivo / iQOO (FuntouchOS / OriginOS)**: App Info -> Battery -> select **Unrestricted** / allow **High background power usage**.
- **Oppo / Realme / OnePlus (ColorOS / OxygenOS)**: App Info -> Battery usage -> enable **Allow background activity** and **Allow auto-launch**.
- **Samsung (OneUI)**: App Info -> Battery -> **Unrestricted**, and ensure Dynamic Island is not inside *Sleeping* or *Deep sleeping apps*.
- **Pixel / AOSP**: Set App Battery Usage to **Unrestricted**.

---

## Build from Source

### Prerequisites
- JDK 17
- Android SDK Platform 34 (`compileSdk = 34`, `minSdk = 28`)

### Debug Build & Tests
```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

### Release Signed APK
1. Copy `keystore.properties.example` to `keystore.properties` (never commit `keystore.properties` or `*.jks`).
2. Fill in your keystore path (`storeFile`), alias, and passwords.
3. Build the release APK:
   ```bash
   ./gradlew assembleRelease
   ```
   Output APK: `app/build/outputs/apk/release/app-release.apk`

---

## Maintaining & Shipping Future Updates

1. Implement your fix or feature on a branch and verify:
   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease
   ```
2. Bump `versionCode` and `versionName` inside `app/build.gradle.kts` (e.g. `versionCode = 2`, `versionName = "1.0.1"`).
3. Document changes in `CHANGELOG.md`.
4. Commit, tag, and push:
   ```bash
   git add .
   git commit -m "Release v1.0.1"
   git tag v1.0.1
   git push origin main --tags
   ```
5. Attach `app-release.apk` to a GitHub Release for tag `v1.0.1` so users can upgrade cleanly with their existing settings preserved.

---

## License

Released under the [MIT License](LICENSE).
