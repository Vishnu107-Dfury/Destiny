# DESTINY v1.0.0 — Release Notes

**Release Date:** 2026-12-03  
**Tag:** `v1.0.0`  
**Repository:** [Vishnu107-Dfury/Destiny](https://github.com/Vishnu107-Dfury/Destiny)

---

## Highlights

DESTINY `v1.0.0` delivers the complete multi-platform group travel ecosystem across **Native Android (Kotlin + Jetpack Compose)**, **Responsive Web Hub (Next.js 15 + React 19)**, and **Firebase + MongoDB + Gemini 2.5 AI Cloud Backend**.

### Key Capabilities in v1.0.0
- **FINZO AI Travel Companion:** 12+ mood-reactive mascot states (`NORMAL`, `EXCITED`, `CELEBRATING`, `CURIOUS`, `SLEEPING`, `SUNNY`, `RAINY`, `SNOWY`, `WINDY`, `HOT`, `ALERT`, `FOCUSED`) with draggable floating AI chat across Android & Web.
- **Dual Financial Ledger (My Wallet + Shared Expenses):**
  - Private **CashBook** live ledger (`Cash In`, `Cash Out`, `Own Expense`) with instant balance totals.
  - Shared trip kitty with **4 split modes** (Equal with exact paise remainder allocation, Percentage 100% check, Exact Amounts, and Custom Shares).
  - **$O(N)$ Greedy Debt Simplification** collapsing cross-member debts into at most $N - 1$ transfers with **1-tap NPCI UPI Intent** (`upi://pay?...`).
- **India-Focused Discovery & Explore India:** Curated Places, Local Foods, Shopping, and Cultural Experiences with live image validation and one-tap itinerary additions.
- **Atmospheric Weather & Adaptive Guidance:** Hourly & multi-day forecasts with weather-reactive FINZO recommendations.
- **Live Journey Telemetry & Safety:** Opt-in Android Foreground Location Service (`FOREGROUND_SERVICE_TYPE_LOCATION`) with live speedometer, ETA, Pause/Resume/End controls, and Emergency SOS quick access.
- **Jetpack Glance Home-Screen Widget:** Periodic 30-minute background refresh via WorkManager showing trip countdown, FINZO mood, weather badge, and kitty progress.
- **Group Chat & QR Code Trip Join:** WhatsApp-style single-line expanding composer, in-context camera/gallery photo sharing, and instant ZXing QR join codes.

---

## Release Package Contents

| Artifact | Description |
| :--- | :--- |
| `Destiny-v1.0.0-android-release-unsigned.apk` | Optimized Android release build (`com.viznu.destiny`, minSdk 26, targetSdk 35). Sign with your release keystore before Play Store distribution. |
| `Destiny-v1.0.0-android-debug.apk` | Ready-to-sideload Android debug APK for instant testing on Android 8.0+ devices. |
| `SHA256SUMS.txt` | SHA-256 verification checksums for all attached APK binaries. |

### Quick Android Sideload (Debug APK)
1. Download `Destiny-v1.0.0-android-debug.apk` from the **Assets** section below.
2. Verify checksum (optional):
   ```powershell
   Get-FileHash .\Destiny-v1.0.0-android-debug.apk -Algorithm SHA256
   ```
3. Transfer to your Android 8.0+ (API 26+) phone and install (enable *Install unknown apps* if prompted), or install via ADB:
   ```powershell
   adb install -r Destiny-v1.0.0-android-debug.apk
   ```

---

## Recent Commits Included
- `89eecf6` — Null-route fallbacks, safe intent guards, hide FAB in chat, refined Discovery image queries
- `e8cb687` — Populated Food, Shopping & Experiences photos/cards and pinned floating pills while scrolling
- `c79d3fe` — Atmospheric hourly/multi-day Weather UI and live Discovery photos/cards
- `7c23b17` — Private `My Wallet` screen in rolling bottom navigation
- `20a9c54` — Cash In/Out locking, white Own Expense option, creditor-only credited status, Shared Expenses rename
- `354a9fd` — CashBook live ledger, color-dot balances, and Home Discovery pill
- `187de1c` / `3264e01` — Animated rolling wheel bottom navigation bar
