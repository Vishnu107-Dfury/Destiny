import Link from "next/link";
import { ShieldCheck, FileText, ArrowLeft, Cloud, MapPin, BarChart3, Sparkles } from "lucide-react";

export interface LegalSection {
  title: string;
  items: string[];
}

interface LegalDocumentViewProps {
  badge: string;
  title: string;
  subtitle: string;
  effectiveDate: string;
  activeTab: "privacy" | "terms";
  sections: LegalSection[];
}

export function LegalDocumentView({
  badge,
  title,
  subtitle,
  effectiveDate,
  activeTab,
  sections,
}: LegalDocumentViewProps) {
  return (
    <div className="destiny-legal-root min-h-screen w-full pb-20 relative overflow-hidden">
      {/* StaticFlamingoBackground lagoon waves, sun halo & flying flamingos (DestinyBirdBranding.kt) */}
      <svg
        aria-hidden="true"
        viewBox="0 0 1440 900"
        preserveAspectRatio="xMidYMid slice"
        className="pointer-events-none fixed inset-0 w-full h-full z-0"
      >
        <path d="M0,510 C400,435 940,595 1440,470 L1440,900 L0,900 Z" fill="#D65A31" fillOpacity="0.055" />
        <path d="M0,650 C500,720 980,560 1440,665 L1440,900 L0,900 Z" fill="#1E5F8A" fillOpacity="0.055" />
        <path d="M0,775 C575,730 1035,830 1440,755 L1440,900 L0,900 Z" fill="#E8789F" fillOpacity="0.065" />
        <circle cx="1240" cy="200" r="64" fill="#D65A31" fillOpacity="0.06" />
        <circle cx="1240" cy="200" r="90" fill="none" stroke="#D65A31" strokeOpacity="0.12" strokeWidth="1.4" strokeDasharray="8 10" />
        <path d="M90,450 C460,320 890,395 1295,190" fill="none" stroke="#E8789F" strokeOpacity="0.14" strokeWidth="1.8" strokeDasharray="10 12" />
      </svg>

      {/* DestinyTopBar with live Crimson Flamingo Pin + Light/Dark Calligraphic Wordmark */}
      <header
        className="sticky top-0 z-30 backdrop-blur-xl border-b"
        style={{
          backgroundColor: "color-mix(in srgb, var(--d-bg) 88%, transparent)",
          borderColor: "var(--d-outline)",
        }}
      >
        <div className="max-w-4xl mx-auto px-5 h-16 flex items-center justify-between gap-3">
          <Link href="/" className="flex items-center gap-2.5 shrink-0">
            <img
              src="/brand/destiny-logo.png"
              alt="DESTINY"
              className="w-9 h-9 rounded-full shadow-sm"
            />
            <img
              src="/brand/destiny-wordmark-light.png"
              alt="Destiny"
              className="destiny-wordmark-light-only h-9 w-auto"
            />
            <img
              src="/brand/destiny-wordmark-dark.png"
              alt="Destiny"
              className="destiny-wordmark-dark-only h-9 w-auto"
            />
          </Link>
          <div className="flex items-center gap-2">
            <Link
              href="/privacy"
              className="px-3.5 py-1.5 rounded-full text-xs font-bold transition"
              style={
                activeTab === "privacy"
                  ? { backgroundColor: "var(--d-primary)", color: "#FFFFFF" }
                  : {
                      backgroundColor: "var(--d-surface)",
                      color: "var(--d-muted)",
                      border: "1px solid var(--d-outline)",
                    }
              }
            >
              Privacy Policy
            </Link>
            <Link
              href="/terms"
              className="px-3.5 py-1.5 rounded-full text-xs font-bold transition"
              style={
                activeTab === "terms"
                  ? { backgroundColor: "var(--d-primary)", color: "#FFFFFF" }
                  : {
                      backgroundColor: "var(--d-surface)",
                      color: "var(--d-muted)",
                      border: "1px solid var(--d-outline)",
                    }
              }
            >
              Terms of Service
            </Link>
          </div>
        </div>
      </header>

      <main className="relative z-10 max-w-4xl mx-auto px-5 py-7 space-y-5">
        <Link
          href="/"
          className="inline-flex items-center gap-1.5 text-xs font-semibold"
          style={{ color: "var(--d-muted)" }}
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to Destiny
        </Link>

        {/* SettingsScreen.kt Header Pattern: ExtraBold Title + 72px 3-Color Accent Bar */}
        <div className="flex items-start justify-between gap-4">
          <div className="space-y-2.5">
            <div
              className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-wider"
              style={{
                backgroundColor: "var(--d-primary-soft)",
                color: "var(--d-primary-ink)",
              }}
            >
              {activeTab === "privacy" ? (
                <ShieldCheck className="w-3.5 h-3.5" style={{ color: "var(--d-primary)" }} />
              ) : (
                <FileText className="w-3.5 h-3.5" style={{ color: "var(--d-primary)" }} />
              )}
              <span>{badge}</span>
            </div>
            <h1
              className="text-3xl font-extrabold tracking-tight leading-tight"
              style={{ color: "var(--d-ink)", fontFamily: "'Outfit', sans-serif" }}
            >
              {title}
            </h1>
            <div
              className="w-[72px] h-1 rounded-full"
              style={{
                background:
                  "linear-gradient(90deg, var(--d-primary), var(--d-finzo-pink), var(--d-ocean))",
              }}
            />
          </div>

          <div
            className="w-20 h-20 shrink-0 rounded-2xl p-2 flex items-center justify-center border"
            style={{
              backgroundColor: "var(--d-finzo-soft)",
              borderColor: "var(--d-outline)",
            }}
          >
            <img
              src="/brand/finzo-flamingo.png"
              alt="FINZO Flamingo Mascot"
              className="w-full h-full object-contain"
            />
          </div>
        </div>

        <p className="text-sm leading-relaxed" style={{ color: "var(--d-muted)" }}>
          {subtitle}
        </p>

        <div className="flex flex-wrap gap-2 text-xs font-bold">
          <span
            className="px-3 py-1 rounded-full"
            style={{ backgroundColor: "var(--d-ocean-soft)", color: "var(--d-ocean-ink)" }}
          >
            Effective: {effectiveDate}
          </span>
          <span
            className="px-3 py-1 rounded-full"
            style={{ backgroundColor: "var(--d-surface-sand)", color: "var(--d-ink)" }}
          >
            App ID: com.viznu.destiny
          </span>
          <span
            className="px-3 py-1 rounded-full"
            style={{ backgroundColor: "var(--d-finzo-soft)", color: "var(--d-ink)" }}
          >
            Smart India Travel Companion
          </span>
        </div>

        {/* In-App PrivacySecurityScreen.kt 4-Toggle Control Panel */}
        {activeTab === "privacy" && (
          <section
            className="rounded-3xl p-5 border backdrop-blur-md space-y-3"
            style={{
              backgroundColor: "var(--d-surface)",
              borderColor: "var(--d-outline)",
            }}
          >
            <div className="text-xs font-extrabold uppercase tracking-wider" style={{ color: "var(--d-ocean)" }}>
              In-App Privacy &amp; Security Controls (Settings &rarr; Manage Privacy)
            </div>
            <div className="grid sm:grid-cols-2 gap-3">
              <div className="flex items-start gap-3 p-3 rounded-2xl border" style={{ borderColor: "var(--d-outline)", backgroundColor: "var(--d-surface-solid)" }}>
                <div className="w-9 h-9 rounded-xl flex items-center justify-center shrink-0" style={{ backgroundColor: "color-mix(in srgb, var(--d-primary) 14%, transparent)" }}>
                  <Cloud className="w-4 h-4" style={{ color: "var(--d-primary)" }} />
                </div>
                <div>
                  <div className="text-xs font-bold" style={{ color: "var(--d-ink)" }}>Sync trips to cloud</div>
                  <div className="text-[11px]" style={{ color: "var(--d-muted)" }}>Required so trips, itineraries, and group expenses sync across devices.</div>
                </div>
              </div>
              <div className="flex items-start gap-3 p-3 rounded-2xl border" style={{ borderColor: "var(--d-outline)", backgroundColor: "var(--d-surface-solid)" }}>
                <div className="w-9 h-9 rounded-xl flex items-center justify-center shrink-0" style={{ backgroundColor: "color-mix(in srgb, var(--d-green) 14%, transparent)" }}>
                  <MapPin className="w-4 h-4" style={{ color: "var(--d-green)" }} />
                </div>
                <div>
                  <div className="text-xs font-bold" style={{ color: "var(--d-ink)" }}>Share location during journey</div>
                  <div className="text-[11px]" style={{ color: "var(--d-muted)" }}>Opt-in only; shared strictly while an active Live Journey is running.</div>
                </div>
              </div>
              <div className="flex items-start gap-3 p-3 rounded-2xl border" style={{ borderColor: "var(--d-outline)", backgroundColor: "var(--d-surface-solid)" }}>
                <div className="w-9 h-9 rounded-xl flex items-center justify-center shrink-0" style={{ backgroundColor: "color-mix(in srgb, var(--d-ocean) 14%, transparent)" }}>
                  <BarChart3 className="w-4 h-4" style={{ color: "var(--d-ocean)" }} />
                </div>
                <div>
                  <div className="text-xs font-bold" style={{ color: "var(--d-ink)" }}>Allow usage analytics</div>
                  <div className="text-[11px]" style={{ color: "var(--d-muted)" }}>Optional diagnostics to improve reliability without tracking personal trips.</div>
                </div>
              </div>
              <div className="flex items-start gap-3 p-3 rounded-2xl border" style={{ borderColor: "var(--d-outline)", backgroundColor: "var(--d-surface-solid)" }}>
                <div className="w-9 h-9 rounded-xl flex items-center justify-center shrink-0" style={{ backgroundColor: "color-mix(in srgb, var(--d-finzo-pink) 18%, transparent)" }}>
                  <Sparkles className="w-4 h-4" style={{ color: "var(--d-finzo-pink)" }} />
                </div>
                <div>
                  <div className="text-xs font-bold" style={{ color: "var(--d-ink)" }}>Receive travel tips &amp; offers</div>
                  <div className="text-[11px]" style={{ color: "var(--d-muted)" }}>Optional destination highlights and seasonal recommendations across India.</div>
                </div>
              </div>
            </div>
          </section>
        )}

        {/* Translucent Destiny Cards matching SettingsScreen.kt */}
        <div className="space-y-3.5">
          {sections.map((section, idx) => (
            <section
              key={idx}
              className="p-5 rounded-3xl border backdrop-blur-md space-y-2.5"
              style={{
                backgroundColor: "var(--d-surface)",
                borderColor: "var(--d-outline)",
              }}
            >
              <h2
                className="text-base font-bold"
                style={{ color: "var(--d-ink)", fontFamily: "'Outfit', sans-serif" }}
              >
                {section.title}
              </h2>
              <ul className="space-y-1.5 text-sm leading-relaxed list-disc pl-5" style={{ color: "var(--d-muted)" }}>
                {section.items.map((item, i) => (
                  <li key={i}>{item}</li>
                ))}
              </ul>
            </section>
          ))}
        </div>

        <footer
          className="p-5 rounded-3xl border text-xs space-y-1.5"
          style={{
            backgroundColor: "var(--d-surface-sand)",
            borderColor: "var(--d-outline)",
            color: "var(--d-muted)",
          }}
        >
          <p className="font-bold" style={{ color: "var(--d-ink)" }}>
            Contact &amp; Account Deletion Support
          </p>
          <p>
            Questions, privacy inquiries, or deletion assistance can be submitted via{" "}
            <a
              href="https://github.com/Vishnu107-Dfury/Destiny/issues"
              target="_blank"
              rel="noreferrer"
              className="font-semibold underline"
              style={{ color: "var(--d-primary)" }}
            >
              github.com/Vishnu107-Dfury/Destiny
            </a>{" "}
            or directly inside the Android app under Settings &rarr; Account info &rarr; Delete Account.
          </p>
        </footer>
      </main>
    </div>
  );
}
