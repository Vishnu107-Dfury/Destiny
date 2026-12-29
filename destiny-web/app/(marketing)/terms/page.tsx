import type { Metadata } from "next";
import { LegalDocumentView, type LegalSection } from "@/components/LegalDocumentView";

export const metadata: Metadata = {
  title: "Terms of Service — DESTINY Travel Companion",
  description:
    "Terms of Service governing use of the DESTINY Android application (com.viznu.destiny) and Web Hub.",
};

const TERMS_SECTIONS: LegalSection[] = [
  {
    title: "1. Acceptance & Eligibility",
    items: [
      "By creating an account or using the DESTINY Android application (com.viznu.destiny) or Web Hub, you agree to these Terms of Service and our Privacy Policy.",
      "You are responsible for maintaining the confidentiality of your login credentials and for all activity conducted under your account.",
    ],
  },
  {
    title: "2. Group Trips, Expenses & Settlements",
    items: [
      "DESTINY provides collaborative tools for trip planning, CashBook personal tracking, shared expense splitting, and O(N) settlement calculations.",
      "Calculated balances and UPI intent links are informational helpers between group members; DESTINY is not a bank, escrow service, or licensed payment intermediary.",
      "Always verify payee details and amounts inside your UPI application before authorizing any transfer.",
    ],
  },
  {
    title: "3. AI Guidance, Weather & Navigation Disclaimers",
    items: [
      "FINZO AI itineraries, destination highlights, and weather advisories are generated for travel inspiration and planning convenience; verify local conditions, road closures, and venue timings independently.",
      "Never interact with Live Journey telemetry controls while driving; always obey local traffic laws and prioritize road safety.",
      "Emergency SOS features launch your device's system dialer/messaging apps and depend on carrier/network availability.",
    ],
  },
  {
    title: "4. Acceptable Use & Content",
    items: [
      "You agree not to upload unlawful, abusive, or infringing content in group chats, trip descriptions, or receipt attachments.",
      "You retain ownership of the trip details and media you submit, granting DESTINY only the permission required to store and synchronize them with your selected trip participants.",
    ],
  },
  {
    title: "5. Termination & Changes",
    items: [
      "You may stop using DESTINY and delete your account at any time from Settings -> Account -> Delete Account.",
      "We may update these terms as new platform capabilities ship; continued use after updates indicates acceptance of the revised terms.",
    ],
  },
];

export default function TermsOfServicePage() {
  return (
    <LegalDocumentView
      badge="Terms of Service"
      title="DESTINY Terms of Service"
      subtitle="Clear terms covering group trip collaboration, UPI settlement helpers, AI itinerary guidance, and account responsibilities."
      effectiveDate="December 29, 2026"
      activeTab="terms"
      sections={TERMS_SECTIONS}
    />
  );
}
