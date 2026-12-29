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

### Short Description (Max 80 characters — 79 chars)
```text
Plan trips, invite friends, chat live, split bills via UPI & ask FINZO chatbot.
```

### Full Description (Concise — ~990 / 4,000 characters)
```text
DESTINY is your smart India group travel companion—uniting trip planning, Connect (crew invites & live chat), CashBook expense ledgers, 1-tap UPI splits, and the FINZO Mascot AI Chatbot.

KEY FEATURES

• Connect (Invite & Chat Live): Invite friends in 1 tap using QR codes or share links, manage approvals, and chat in real time with camera & gallery photo sharing.
• FINZO Mascot AI Chatbot: Chat anytime with your 12-mood Pink Flamingo mascot bot for day-wise itineraries, weather-smart route swaps, budget insights, and local picks.
• My Wallet & Shared Expenses: Keep personal CashBook entries private while splitting group bills 4 ways (Equal, Percentage, Exact, or Shares) with O(N) simplification and 1-tap UPI pay links.
• Explore India & Weather: Discover curated India places, food, shopping, and experiences plus hourly forecasts and a home-screen Glance widget.
• Opt-In Live Journey & SOS: Share live speed and ETA strictly when active with Pause/End controls, plus quick Emergency SOS dialer intents.

Privacy-first controls let you manage sync, location, and account deletion anytime inside Settings.
```

---

## 2. Play Store Graphics & Screenshots Ready to Upload

| Play Console Slot | Required Size | Ready File in Repository |
| :--- | :--- | :--- |
| **App Icon** | `512 × 512` PNG | [playstore-icon-512.png](docs/assets/playstore-icon-512.png) |
| **Feature Graphic 1 (Warm Sand)** | `1024 × 500` / `2048 × 1000` HD PNG | [playstore-feature-graphic.png](docs/assets/playstore-feature-graphic.png) · [HD](docs/assets/playstore-feature-graphic-hd.png) |
| **Feature Graphic 2 (Lagoon Aurora)** | `1024 × 500` / `2048 × 1000` HD PNG | [playstore-feature-graphic-aurora.png](docs/assets/playstore-feature-graphic-aurora.png) · [HD](docs/assets/playstore-feature-graphic-aurora-hd.png) |
| **Feature Graphic 3 (Connect & FINZO)** | `1024 × 500` / `2048 × 1000` HD PNG | [playstore-feature-graphic-connect-finzo.png](docs/assets/playstore-feature-graphic-connect-finzo.png) · [HD](docs/assets/playstore-feature-graphic-connect-finzo-hd.png) |
| **Feature Graphic 4 (Explore India & Live GPS)** | `1024 × 500` / `2048 × 1000` HD PNG | [playstore-feature-graphic-india-live.png](docs/assets/playstore-feature-graphic-india-live.png) · [HD](docs/assets/playstore-feature-graphic-india-live-hd.png) |
| **Phone Screenshot 1** | 9:16 PNG | [01-home-dashboard.png](docs/assets/screenshots/01-home-dashboard.png) |
| **Phone Screenshot 2** | 9:16 PNG | [02-wallet-ledger.png](docs/assets/screenshots/02-wallet-ledger.png) |
| **Phone Screenshot 3** | 9:16 PNG | [03-discovery-india.png](docs/assets/screenshots/03-discovery-india.png) |
| **Phone Screenshot 4** | 9:16 PNG | [04-weather-adaptive.png](docs/assets/screenshots/04-weather-adaptive.png) |
| **Phone Screenshot 5** | 9:16 PNG | [05-ai-itinerary.png](docs/assets/screenshots/05-ai-itinerary.png) |
| **Phone Screenshot 6** | 9:16 PNG | [06-live-journey.png](docs/assets/screenshots/06-live-journey.png) |
| **Phone Screenshot 7** | 9:16 PNG | [07-connect-chat.png](docs/assets/screenshots/07-connect-chat.png) |

---

## 3. Firebase Hosting URLs (for Play Console Setup)

After deploying Firebase Hosting (`firebase deploy --only hosting`), enter these URLs in Google Play Console:

| Play Console Field | Firebase Hosting URL |
| :--- | :--- |
| **Website / Marketing URL** | `https://destiny-a2f1a.web.app` |
| **Connect (Invite & Chat) Page** | `https://destiny-a2f1a.web.app/connect` |
| **Features & FINZO Chatbot Page** | `https://destiny-a2f1a.web.app/features` |
| **Privacy Policy URL** | `https://destiny-a2f1a.web.app/privacy` |
| **Account Deletion URL (Data Safety)** | `https://destiny-a2f1a.web.app/delete-account` |
| **Terms of Service URL** | `https://destiny-a2f1a.web.app/terms` |

---

## 4. Play Console Category, Data Safety & Permissions Reference

- **App Category:** `Travel & Local`
- **Tags:** `Travel`, `Trip Planner`, `Expense Tracker`, `Group Travel`, `India Travel`
- **Content Rating:** Everyone / PEGI 3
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

### Step B: Build Signed Android App Bundle (`.aab`) for Google Play
1. In **Android Studio**: **Build → Generate Signed Bundle / APK → Android App Bundle**, choose your keystore (`new-upload-keystore.jks`, never commit passwords or `.jks` to Git), and select `release`.
2. Or via Gradle CLI:
   ```powershell
   $env:JAVA_HOME = "D:\Anddroid Studio\jbr"
   cd D:\Destiny\android
   .\gradlew bundleRelease --no-configuration-cache
   ```
   Output bundle: `android/app/build/outputs/bundle/release/app-release.aab`
3. Register the **Play App Signing** & upload-key **SHA-1 / SHA-256** fingerprints in **Firebase Console → Project Settings → Android App (`com.viznu.destiny`)**.
