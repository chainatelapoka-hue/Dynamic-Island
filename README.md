<div align="center">

# Dynamic Island for Android

**A fluid, punch-hole-aware Dynamic Island experience for Android 9–14+ built with Kotlin & Jetpack Compose.**  
100% offline with **zero `INTERNET` permission** — your notifications, OTPs, clipboard items, calls, and settings never leave your phone.

[![Android CI](https://github.com/hrxhit/Dynamic-Island-Supports-Android-13-/actions/workflows/android.yml/badge.svg)](https://github.com/hrxhit/Dynamic-Island-Supports-Android-13-/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-30D158.svg)](LICENSE)
![Min SDK](https://img.shields.io/badge/Android-9%2B%20(API%2028%E2%80%9334)-111315)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF)
![Offline Only](https://img.shields.io/badge/Network-Zero%20INTERNET%20Permission-0A84FF)

[Features](#features) · [Universal OTP Flow](#universal-otp--confirmation-codes) · [Architecture](#architecture) · [Permissions](#permissions--privacy) · [Install & OEM Setup](#first-time-setup--oem-guides) · [Build from Source](#build-from-source)

</div>

---

## Why This Project?

Most Dynamic Island clones either bundle ads/analytics, drain battery continuously in the background, hardcode center punch-hole coordinates for one phone model, or miss critical alerts from email and caller-ID apps.

This app is engineered to be **lightweight, hardware-adaptive, and strictly local**:
- **Works across punch-hole layouts** (center, left, or right cutouts via Android `DisplayCutout` + `±180dp` calibration).
- **Zero telemetry or network code**: `AndroidManifest.xml` does **not** declare `android.permission.INTERNET`.
- **Battery-disciplined**: halts Compose animations, cancels background jobs, hides the overlay (`View.GONE`), and unregisters the gyroscope listener immediately on `ACTION_SCREEN_OFF`.

---

## Features

<table>
<tr>
<td width="50%" valign="top">

### Hardware & Gestures
- **Cutout-Aware Capsule Engine**: Auto-detects hardware cutout bounds (`Auto`, `Center`, `Left`, `Right`) with 1dp live adjustment (`X`, `Y`, `Width`, `Height`, `Corner Curve`).
- **4 Independent Gestures**: Configure **Double-Tap**, **Swipe Left**, **Swipe Right**, and **Long-Press (Hold)** separately.
- **QR / UPI Payment Picker**: Trigger PhonePe, Google Pay, Paytm, BHIM, CRED, Amazon Pay, or **any installed QR/UPI app** directly from a tap or swipe.
- **Lockscreen & Fullscreen Respect**: Optional lockscreen redaction (`••••` / `"OTP hidden"`), landscape auto-hide, and Accessibility fullscreen detection.

</td>
<td width="50%" valign="top">

### Live Pills & Controls
- **Universal OTP Capsule**: Detects OTPs across SMS, Truecaller, Gmail, Outlook, GitHub, Discord, and banking alerts — displaying the **host app icon** (e.g., Mail icon for a GitHub email code), the **code right in compact view**, and **1-tap Copy** when expanded.
- **Calls & Quick Calls Dock**: Live Cellular + WhatsApp call controls (mute, speaker, answer, hang up) plus a 5-contact Quick Calls dock configurable for **Normal Call**, **WhatsApp Voice**, or **WhatsApp Video** globally and per contact.
- **Media & Live Activities**: Album-art glow, seek scrubber, waveform equalizer, Maps turn-by-turn navigation, ride/delivery stage steppers, upload/download rings, Focus Timer, Torch badge, and Bluetooth accessory battery popups.
- **Drop Shelf & App Arc**: Ephemeral RAM clipboard shelf (`EXTRA_IS_SENSITIVE` respected), edge Brightness/Volume scrubber, and recent-apps radial arc.

</td>
</tr>
</table>

---

## Universal OTP & Confirmation Codes

```
  Gmail / Truecaller / Messages Notification
        │
        ├─ Scans title, body, bigText & bundled InboxStyle lines (ignores footer years / ZIPs)
        ├─ Identifies sender/service (e.g. GitHub, HDFC, Google, Discord)
        │
        ▼
  Compact Pill  ──▶  [Host App Icon] GitHub   📷   482910
        │
     Tap / Expand
        │
        ▼
  Expanded Card ──▶  [Host App Icon] GitHub OTP (via Gmail)  +  [ 📋 Copy OTP   482910 ]
```

- **Host app badge clarity**: When an email confirmation code arrives (for example, a GitHub login code inside Gmail), the pill displays the **mail/host app icon** so you immediately know where the code came from.
- **Privacy friendly**: Toggle **Mask OTP in Compact Pill** to show `••••` on screen while keeping 1-tap expand-to-copy (marked `ClipDescription.EXTRA_IS_SENSITIVE` on Android 13+).

---

## Companion App & Setup Flow

- **Beginner-Friendly Setup Wizard**: 4-step guided onboarding with direct shortcuts for Display Over Apps, Notification Access, Android 13+ Restricted Settings, Battery Exemption, and Cutout Calibration.
- **Two-Mode Control Studio**: Crisp light Overview dashboard + Obsidian dark Studio controls with live interactive preview, notification blocklist, inline reply chips (`👍`, `OK`, `Busy`), offline JSON settings backup/restore, and local-only crash inspection (`filesDir/last_crash.txt`).

---

## Battery & Performance Design

| Mechanism | How It Saves Power |
|---|---|
| **`ACTION_SCREEN_OFF` Lockdown** | Calls `lifecycleOwner.onStop()`, sets overlay + hitbox `View.GONE`, stops `GyroMotionTracker`, and cancels reveal/sync coroutines. |
| **Screen-Off Notification/Media Gating** | `IslandNotificationListener` and `MediaSessionTracker` skip bitmap parsing and heavy updates while the display is off, syncing once on wake. |
| **Visibility-Scoped Sensors** | Motion parallax sensor registers only while the overlay is visibly active on screen. |
| **Fast-Path Battery Ticks** | Skips redundant `BatteryManager` / `Settings` IPC calls during routine unplugged battery broadcasts. |
| **R8 & Resource Shrinking** | Release builds compile with `isMinifyEnabled = true` and `isShrinkResources = true`. |

---

## Architecture

```
com.harshit.dynamicisland/
├── engine/      # IslandController, IslandActivity models, CutoutHelper, MediaActionBridge
├── feature/     # Modular extractors & utilities:
│   ├── bluetooth/   call-audio & accessory battery tracking
│   ├── calls/       Cellular + WhatsApp call extraction & Quick Calls routing
│   ├── live/        Maps navigation, transfers, delivery stage steppers
│   ├── media/       MediaSessionTracker & album art extraction
│   ├── motion/      GyroMotionTracker (visibility-gated parallax)
│   ├── notifications/ NotificationExtractor & context-scored OtpDetector
│   ├── shelf/       DropShelfManager (ephemeral RAM clipboard/OTP vault)
│   ├── switcher/    AppSwitcherHelper (recent apps & UsageStats sorting)
│   ├── upi/         QR / UPI payment app detection & launcher
│   └── utilities/   BuiltInUtilitiesManager (Timer, Torch, Edge Brightness/Volume)
├── service/     # IslandOverlayService, IslandNotificationListener, IslandAccessibilityService
├── state/       # IslandConfig (preferences, JSON import/export)
├── receiver/    # BootReceiver
└── ui/          # DynamicIslandEngineView, cards/, StudioScreens, Onboarding
```

---

## Permissions & Privacy

> **Strict Offline Policy:** `AndroidManifest.xml` has **no `INTERNET` permission**. There are no analytics SDKs, no remote endpoints, and no crash uploaders.

| Permission | Status | Purpose |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | Required* | Floating Island overlay around the front camera cutout (*or use Accessibility overlay mode). |
| `NotificationListenerService` | Required | Local parsing of notifications, OTPs, media sessions, calls, and live navigation/delivery updates. |
| **Battery Optimization Exemption** | Recommended | Keeps the overlay alive against aggressive OEM background task killers. |
| `AccessibilityService` | Optional | Renders above the status bar scrim and detects Quick Settings / fullscreen playback to auto-hide. |
| `READ_CONTACTS`, `CALL_PHONE` | Optional | Quick Calls contact picker and direct call initiation (falls back cleanly to Phone Dialer without `CALL_PHONE`). |
| `BLUETOOTH_CONNECT` (API 31+) | Optional | Connected audio device name and battery indicator. |
| `PACKAGE_USAGE_STATS` | Optional | Orders recent apps dynamically in the App Arc switcher. |
| `WRITE_SETTINGS` | Optional | Enables hardware brightness control inside the Edge Scrubber. |

---

## First-Time Setup & OEM Guides

<details>
<summary><strong>Android 13+ "Restricted Settings" Sideload Fix (Click to expand)</strong></summary>

When sideloading an APK outside the Play Store on Android 13+, **Notification Access** and **Accessibility** toggles may appear greyed out:

1. Open **Settings → Apps → Dynamic Island** (or tap **Open App Info** in the Setup Wizard).
2. Tap the **⋮** overflow menu in the top-right corner.
3. Tap **Allow restricted settings** and authenticate with your PIN/biometrics.
4. Return to Dynamic Island and enable **Notification Access** / **Accessibility**.

</details>

<details>
<summary><strong>OEM Background / Battery Keep-Alive Guide (Click to expand)</strong></summary>

- **Xiaomi / Redmi / POCO (MIUI / HyperOS):** App Info → enable **Autostart**, Battery saver → **No restrictions**, lock app in Recents if needed.
- **Vivo / iQOO (FuntouchOS / OriginOS):** App Info → Battery → **Unrestricted** / allow **High background power usage**.
- **Oppo / Realme / OnePlus (ColorOS / OxygenOS):** App Info → Battery usage → enable **Allow background activity** & **Allow auto-launch**.
- **Samsung (One UI):** App Info → Battery → **Unrestricted**; remove from *Sleeping* / *Deep sleeping apps*.
- **Pixel / AOSP:** App Battery Usage → **Unrestricted**.

</details>

---

## Build from Source

### Prerequisites
- **JDK 17**
- **Android SDK Platform 34** (`compileSdk = 34`, `minSdk = 28`, `targetSdk = 34`)

### Clone, Test & Build
```bash
git clone https://github.com/hrxhit/Dynamic-Island-Supports-Android-13-.git
cd Dynamic-Island-Supports-Android-13-

# Run JVM unit tests, lint checks, and debug build
./gradlew testDebugUnitTest lintDebug assembleDebug
```

### Signed Release APK
```bash
cp keystore.properties.example keystore.properties
# Fill in storeFile, storePassword, keyAlias, keyPassword inside keystore.properties

./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

---

## Contributing & Releases

1. Fork or branch from `main`, implement your changes, and verify locally:
   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease
   ```
2. For tagged releases: bump `versionCode` / `versionName` in `app/build.gradle.kts`, update [CHANGELOG.md](CHANGELOG.md), tag (`git tag vX.Y.Z`), and push `main --tags`.
3. Bug reports and feature PRs are welcome — check `.github/ISSUE_TEMPLATE/bug_report.yml` when reporting device-specific cutout or notification issues.

---

## License

Released under the [MIT License](LICENSE).
