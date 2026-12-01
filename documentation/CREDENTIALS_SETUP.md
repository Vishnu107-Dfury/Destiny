# DESTINY — External API Credentials & Integration Guide

**Document Version:** 1.0.0  
**Security Level:** Confidential — Never commit real credentials to Version Control  

---

## 1. Security & Key Management Protocols

1. **Client Zero-Secret Principle:** Client-side bundles (Android APK/AAB and Next.js static client assets) must **never** contain raw API keys with write permissions, private keys, or sensitive service secrets.
2. **Firebase Secret Manager for Cloud Functions:** All third-party secrets used by backend services (Gemini API, Weather API, Server-side Maps, OCR) are provisioned via Google Cloud Secret Manager integrated with Firebase Cloud Functions v2.
3. **Restricted Client Keys:** Android Maps SDK keys are restricted strictly by package name (`com.destiny.app`) and SHA-1 signing certificates in the Google Cloud Console.
4. **Environment Isolation:** Local development utilizes git-ignored configuration files:
   * Android: `android/local.properties`
   * Next.js: `destiny-web/.env.local`
   * Cloud Functions: `functions/.env.local` (for emulator testing)

---

## 2. Credentials Checklist & Matrix

| Service | Purpose | Secret Name / Variable | Storage Location | Key Acquisition Link |
| :--- | :--- | :--- | :--- | :--- |
| **Firebase Android** | Core Backend, Auth, Firestore | `google-services.json` | `android/app/google-services.json` | [Firebase Console](https://console.firebase.google.com/) |
| **Firebase Web** | Web SDK Config | `NEXT_PUBLIC_FIREBASE_*` | `destiny-web/.env.local` | [Firebase Console](https://console.firebase.google.com/) |
| **Google Maps SDK** | Android Map rendering & Places | `MAPS_API_KEY` | `android/local.properties` | [Google Cloud Console](https://console.cloud.google.com/google/maps-apis) |
| **Google Routes API**| Server-side route & ETA compute | `GOOGLE_ROUTES_API_KEY` | Firebase Secret Manager | [Google Cloud Console](https://console.cloud.google.com/) |
| **Google Gemini API**| AI Itinerary & Budget Advisor | `GEMINI_API_KEY` | Firebase Secret Manager | [Google AI Studio](https://aistudio.google.com/) |
| **OpenWeather API** | Weather alerts & FINZO triggers | `OPENWEATHER_API_KEY` | Firebase Secret Manager | [OpenWeatherMap](https://openweathermap.org/api) |
| **Google Sign-In** | OAuth 2.0 Web Client ID | `GOOGLE_WEB_CLIENT_ID`| `android/local.properties` & Web `.env` | [Google Cloud Credentials](https://console.cloud.google.com/apis/credentials) |
| **Cloud Vision OCR** | Web Receipt Scanner Fallback | Service Account JSON | Firebase Admin Environment | [Google Cloud IAM](https://console.cloud.google.com/iam-admin) |

---

## 3. Configuration Templates

### 3.1 Android: `android/local.properties`
```properties
# Android SDK location
sdk.dir=C:\\Users\\vishnu bharathi . B\\AppData\\Local\\Android\\Sdk

# Google Maps Android SDK Key (Restricted to SHA-1 + Package com.destiny.app)
MAPS_API_KEY=YOUR_RESTRICTED_GOOGLE_MAPS_KEY_HERE

# Google Sign-In Web Client ID for Android Credential Manager
GOOGLE_WEB_CLIENT_ID=YOUR_GOOGLE_WEB_OAUTH_CLIENT_ID.apps.googleusercontent.com
```

### 3.2 Web: `destiny-web/.env.local`
```bash
# Firebase Client Configuration (Public variables for Web SDK)
NEXT_PUBLIC_FIREBASE_API_KEY=AIzaSy...
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=destiny-app-prod.firebaseapp.com
NEXT_PUBLIC_FIREBASE_PROJECT_ID=destiny-app-prod
NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET=destiny-app-prod.appspot.com
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=1234567890
NEXT_PUBLIC_FIREBASE_APP_ID=1:1234567890:web:abcdef
NEXT_PUBLIC_FIREBASE_MEASUREMENT_ID=G-XXXXXXXXXX

# Firebase App Check (reCAPTCHA Enterprise Site Key)
NEXT_PUBLIC_RECAPTCHA_SITE_KEY=6Ld...

# Google OAuth Client ID for Web Sign-In
NEXT_PUBLIC_GOOGLE_CLIENT_ID=YOUR_GOOGLE_WEB_OAUTH_CLIENT_ID.apps.googleusercontent.com
```

### 3.3 Firebase Functions: Secret Manager Setup Commands
```bash
# Set Gemini API Key for AI trip planner & budget advisor
firebase functions:secrets:set GEMINI_API_KEY

# Set OpenWeather API Key for weather fetch and Finzo triggers
firebase functions:secrets:set OPENWEATHER_API_KEY

# Set Google Routes API Key for server-side matrix and distance calculations
firebase functions:secrets:set GOOGLE_ROUTES_API_KEY
```

---

## 4. Setup Procedures

### 4.1 Firebase Project Setup
1. Create a Firebase project named `destiny-app` in the Firebase Console.
2. Enable Authentication providers:
   * **Email/Password**
   * **Google** (Configure OAuth consent screen with support email).
3. Create a Cloud Firestore database in Native Mode.
4. Enable Cloud Storage and configure default security rules.
5. Register the Android App:
   * Package Name: `com.destiny.app`
   * Generate SHA-1 via `./gradlew signingReport` and add SHA-1 and SHA-256 to Firebase Console.
   * Download `google-services.json` and place in `android/app/`.
6. Register the Web App:
   * Copy the configuration keys to `destiny-web/.env.local`.

### 4.2 Google Maps & Places
1. In Google Cloud Console, enable:
   * *Maps SDK for Android*
   * *Places API (New)*
   * *Routes API*
2. Create an API Key restricted to Android apps:
   * Package: `com.destiny.app`
   * SHA-1 fingerprint of debug and release keys.
3. Create a second server-side API Key restricted to IP / Cloud Functions for Routes API.

### 4.3 Google Gemini API
1. Visit Google AI Studio and generate an API key.
2. Bind the key to the Cloud Functions secret `GEMINI_API_KEY`.
3. In `functions/src/ai.ts`, call Gemini 2.5 Flash via `@google/genai` or `@google/generative-ai`.

### 4.4 OpenWeather API
1. Register for an OpenWeather "One Call by Call" or "5 Day Weather Forecast" subscription.
2. Obtain the API Key and store it in Firebase Secrets as `OPENWEATHER_API_KEY`.

### 4.5 UPI Deep Linking (Zero-Credential Integration)
DESTINY uses standard NPCI-compliant deep link schemes on Android:
`upi://pay?pa=<VPA>&pn=<PayeeName>&am=<Amount>&cu=INR&tn=Destiny%20Settlement`
This does not require an API key for recording or initiating settlements. If a full payment gateway (e.g., Razorpay/Cashfree) is contracted in the future, webhook secrets will be securely managed via Cloud Functions.
