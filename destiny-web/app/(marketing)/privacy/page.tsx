import type { Metadata } from "next";
import { LegalDocumentView, type LegalSection } from "@/components/LegalDocumentView";

export const metadata: Metadata = {
  title: "Privacy Policy — DESTINY Travel Companion",
  description:
    "How DESTINY (com.viznu.destiny) collects, uses, protects, and lets you control your account, trip, expense, camera, and opt-in location data.",
};

const PRIVACY_SECTIONS: LegalSection[] = [
  {
    title: "1. Information We Collect",
    items: [
      "Account Information: Name, email address, unique Firebase User ID, and optional profile photo collected via Firebase Authentication (Email/Password or Google Sign-In).",
      "Trip & Group Collaboration Data: Trip titles, destinations, travel dates, day-wise itineraries, checkpoints, to-do lists, and group chat messages or shared photos you choose to upload.",
      "Financial Ledger Data: Private My Wallet (CashBook) entries visible only to you, and Shared Expenses (amounts, categories, split modes, and settlement status) synchronized with your trip members.",
      "Optional Diagnostics & Travel Preferences: Usage reliability telemetry and seasonal destination tips only when you explicitly toggle them on.",
    ],
  },
  {
    title: "2. Opt-In Permissions & Device Access",
    items: [
      "Location (Opt-In Only): Fine and coarse location and the Foreground Location Service run strictly while an active Live Journey is started by you, displaying a persistent notification with Pause, Resume, and End Journey controls. No hidden background tracking is performed.",
      "Camera & Photos: Requested only when you scan a trip QR code, capture or attach receipt/bill images, set your profile photo, or share photos in Group Chat.",
      "Notifications: Optional permission used for trip reminders, group chat updates, shared expense alerts, and active journey telemetry controls.",
      "Emergency SOS: Uses standard Android system dialer and messaging intents (ACTION_DIAL / ACTION_SENDTO) without silent call or SMS permissions.",
    ],
  },
  {
    title: "3. UPI Payments & Financial Security",
    items: [
      "DESTINY generates NPCI-compliant UPI payment intent links (upi://pay?...) that hand off directly to your installed UPI app (such as Google Pay, PhonePe, or Paytm).",
      "DESTINY does not collect, process, or store UPI PINs, bank account numbers, debit/credit card numbers, or payment credentials.",
    ],
  },
  {
    title: "4. AI Processing & Third-Party Services",
    items: [
      "Google Firebase (Authentication, Cloud Firestore, Cloud Storage, Cloud Functions, Analytics) and MongoDB Atlas store and synchronize your account and trip records securely in transit over HTTPS/TLS.",
      "Google Gemini API powers FINZO AI chat and smart itinerary generation using the travel prompts and trip context you submit.",
      "Open-Meteo provides destination weather forecasts using city/location names without personal identity tracking.",
      "We never sell or rent your personal data or trip history to third-party advertisers or data brokers.",
    ],
  },
  {
    title: "5. Your Controls, Retention & Account Deletion",
    items: [
      "In-App Privacy Controls: Manage cloud sync, journey location sharing, analytics, and travel tips anytime in Settings -> Permissions and privacy -> Manage privacy.",
      "Revoking System Permissions: You may revoke Location, Camera, Photos, or Notification access at any time in your device Settings.",
      "Account Deletion: You can permanently delete your account directly from the app via Settings -> Account -> Delete Account, which removes your authentication record and associated user profile.",
    ],
  },
  {
    title: "6. Children's Privacy & Policy Updates",
    items: [
      "DESTINY is not directed to children under 13 years of age (or the applicable age of digital consent in your jurisdiction), and we do not knowingly collect personal data from children.",
      "When material changes are made to this policy, the effective date above will be updated and the revised policy will be published at this URL.",
    ],
  },
];

export default function PrivacyPolicyPage() {
  return (
    <LegalDocumentView
      badge="Privacy Policy"
      title="Your Privacy, Your Choice"
      subtitle="DESTINY is built with transparent, opt-in permissions and zero hidden tracking. Review exactly what data is used across Android and Web."
      effectiveDate="December 29, 2026"
      activeTab="privacy"
      sections={PRIVACY_SECTIONS}
    />
  );
}
