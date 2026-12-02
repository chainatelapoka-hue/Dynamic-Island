# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2026-12-02

### Added
- **Initial Open-Source Release (MIT License)**.
- Guided 4-step **Quick Setup Wizard** with Android 13+ Restricted Settings sideload helper and OEM-specific battery instructions.
- **Multi-Device Cutout Calibration** supporting `Auto`, `Center`, `Left`, and `Right` anchors, `±180dp` horizontal shift, and auto-fit geometry.
- **Configurable Double-Tap, Swipe & Hold Gestures**, including an interactive **QR / Payment App Picker** (PhonePe, Google Pay, Paytm, BHIM, CRED, Amazon Pay, or any installed UPI/QR scanner).
- **Flexible Quick Calls Dock**: choose **Normal Phone Call**, **WhatsApp Voice**, or **WhatsApp Video** globally and per contact, with dialer fallback when WhatsApp or `CALL_PHONE` is unavailable.
- **Category & Privacy Controls**: independent toggles for Calls, Media (with configurable paused-session auto-hide), Notifications (plus per-app blocklist and inline reply preset chips), OTP detection/compact masking, Live Activities, Charging, Ringer/DND, Bluetooth battery popups, and opt-in Drop Shelf clipboard auto-capture (`EXTRA_IS_SENSITIVE` respected).
- **Offline Settings Backup & Diagnostics**: export/import JSON configuration, reset defaults, and inspect/share on-device crash logs (`last_crash.txt`).

### Fixed
- Guarded API 30/33 windowing, haptic, and notification flags for compatibility down to Android 9 (API 28).
- Normalized OEM battery current readings (`mA` vs `uA`) and display brightness scales (`255` through `8191`).
- Moved media metadata icon loading and quick call contact resolution off the main thread.
- Prevented flashlight toggles from triggering external camera hiding, and reduced idle pill GPU backdrop churn when animations are inactive.
