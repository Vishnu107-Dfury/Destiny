# DESTINY — Google Play Store Listing & Firebase Hosting Guide

**Package Name (`applicationId`):** `com.viznu.destiny`  
**Firebase Project ID:** `destiny-a2f1a`  
**Target SDK:** `35` (`minSdk = 26`, Android 8.0+)

---

## 1. Google Play Store Listing Copy

### App Name (Max 30 characters — 25 chars)
```text
DESTINY — AI Group Travel
```

### Short Description (Max 80 characters — 72 chars)
```text
Plan trips with FINZO AI, CashBook ledger, 1-tap UPI splits & live GPS.
```

### Full Description (Max 4000 characters — ~2,150 chars)
```text
DESTINY is your smart India group travel companion—uniting AI-powered trip planning, personal & shared expense ledgers, 1-tap UPI settlements, destination discovery, live weather guidance, and opt-in journey telemetry in one clean experience.

Meet FINZO, your animated 12-mood Pink Flamingo travel companion who adapts to local weather, highlights hidden gems across India, and keeps every trip organized from planning to settlement.

KEY FEATURES

• Dual Financial Ledger (My Wallet + Shared Expenses)
  - Private My Wallet (CashBook): Track your personal Cash In, Cash Out, and Own Expenses privately under your account.
  - Shared Group Ledger: Split trip costs with 4 flexible modes—Equal (paise-exact), Percentage (100% check), Exact Amounts, and Custom Shares.
  - O(N) Debt Simplification & 1-Tap UPI: Automatically minimizes cross-member transfers and launches NPCI-compliant UPI payment links directly in Google Pay, PhonePe, Paytm, or BHIM. DESTINY never stores UPI PINs or bank credentials.

• Gemini AI Itinerary & Trip Hub
  - Choose Private, Public, or One-Day trip planning modes.
  - Generate day-by-day itineraries with realistic drive buffers, cost estimates, and weather-aware schedule swaps.
  - Onboard friends instantly with shareable trip codes or built-in QR code scanning.
  - Stay aligned with Group Chat (photo & camera sharing) and shared route Checkpoints.

• Explore India & Destination Discovery
  - Browse curated Places, Local Food, Shopping, and Cultural Experiences across India and add highlights directly to your itinerary.

• Atmospheric Weather & Home-Screen Glance Widget
  - View hourly and multi-day destination forecasts paired with FINZO mood briefings.
  - Pin the DESTINY Glance widget to your Android home screen for trip countdowns, weather badges, and wallet status at a glance.

• Opt-In Live Journey Telemetry & Emergency SOS
  - Track active road trips strictly on your command via a visible foreground notification with live speed, ETA, Pause, Resume, and End Journey controls—zero hidden background tracking.
  - Quick Emergency SOS triggers your system phone dialer or messaging app safely.

PRIVACY FIRST
You control cloud sync, opt-in journey location sharing, diagnostics, and camera/photo access anytime inside Settings -> Manage privacy, and you can delete your account permanently in-app whenever you choose.
```

---

## 2. Play Store Graphics & Screenshots Ready to Upload

| Play Console Slot | Required Size | Ready File in Repository |
| :--- | :--- | :--- |
| **App Icon** | `512 × 512` PNG | [playstore-icon-512.png](docs/assets/playstore-icon-512.png) |
| **Feature Graphic** | `1024 × 500` PNG | [playstore-feature-graphic.png](docs/assets/playstore-feature-graphic.png) |
| **Phone Screenshot 1** | 9:16 PNG | [01-home-dashboard.png](docs/assets/screenshots/01-home-dashboard.png) |
| **Phone Screenshot 2** | 9:16 PNG | [02-wallet-ledger.png](docs/assets/screenshots/02-wallet-ledger.png) |
| **Phone Screenshot 3** | 9:16 PNG | [03-discovery-india.png](docs/assets/screenshots/03-discovery-india.png) |
| **Phone Screenshot 4** | 9:16 PNG | [04-weather-adaptive.png](docs/assets/screenshots/04-weather-adaptive.png) |
| **Phone Screenshot 5** | 9:16 PNG | [05-ai-itinerary.png](docs/assets/screenshots/05-ai-itinerary.png) |
| **Phone Screenshot 6** | 9:16 PNG | [06-live-journey.png](docs/assets/screenshots/06-live-journey.png) |

---

## 3. Firebase Hosting URLs (for Play Console Setup)

After deploying Firebase Hosting (`firebase deploy --only hosting`), enter these URLs in Google Play Console:

| Play Console Field | Firebase Hosting URL |
| :--- | :--- |
| **Website / Marketing URL** | `https://destiny-a2f1a.web.app` |
| **Privacy Policy URL** | `https://destiny-a2f1a.web.app/privacy` |
| **Account Deletion URL (Data Safety)** | `https://destiny-a2f1a.web.app/delete-account` |
| **Terms of Service URL** | `https://destiny-a2f1a.web.app/terms` |

*(Also update `PrivacySecurityScreen.kt` links if you prefer Firebase Hosting URLs over `https://destiny-mani.onrender.com/privacy` and `/terms`.)*

---

## 4. Play Console Category, Data Safety & Permissions Reference

- **App Category:** `Travel & Local`
- **Tags:** `Travel`, `Trip Planner`, `Expense Tracker`, `Group Travel`, `India Travel`
- **Content Rating:** Everyone / PEGI 3 (no mature/gambling/user-ad networks)
- **Ads:** No (`Contains ads: No`)
- **Account Deletion Supported:** Yes — In-app (`Settings -> Account info -> Delete Account`) + Web URL (`https://destiny-a2f1a.web.app/delete-account`)
- **Data Safety Summary:**
  - **Personal info:** Name, Email address, User IDs (Account functionality, App sync)
  - **Financial info:** User-entered CashBook & group expense ledger amounts only (NOT bank accounts/cards/UPI PINs)
  - **Location:** Approximate & Precise location — *Collected only when user opts in and starts an active Live Journey foreground service; not collected in background*
  - **Photos / Media:** Optional user-selected receipts, profile photos, or Group Chat images
  - **Encryption:** Encrypted in transit via HTTPS/TLS

---

## 5. Deploy to Firebase Hosting & Build Play Store `.aab`

### Step A: Deploy Website to Firebase Hosting (`destiny-a2f1a`)
```powershell
npm install -g firebase-tools
firebase login
cd D:\Destiny
firebase deploy --only hosting
```
Your futuristic landing page, features page, privacy policy, terms, and account deletion page will go live immediately at **`https://destiny-a2f1a.web.app`**.

### Step B: Build Signed Android App Bundle (`.aab`) for Google Play
1. In **Android Studio**: **Build → Generate Signed Bundle / APK → Android App Bundle**, choose your keystore (`new-upload-keystore.jks`, never commit passwords or `.jks` to Git), and select `release`.
2. Or via Gradle CLI (configure `signingConfigs` in `android/app/build.gradle.kts` or sign after build):
   ```powershell
   $env:JAVA_HOME = "D:\Anddroid Studio\jbr"
   cd D:\Destiny\android
   .\gradlew bundleRelease --no-configuration-cache
   ```
   Output bundle: `android/app/build/outputs/bundle/release/app-release.aab`
3. Register the **Play App Signing** & upload-key **SHA-1 / SHA-256** fingerprints in **Firebase Console → Project Settings → Android App (`com.viznu.destiny`)** so Google Sign-In works seamlessly for Play Store installs.
