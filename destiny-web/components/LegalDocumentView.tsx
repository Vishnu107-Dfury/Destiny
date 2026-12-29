import Link from "next/link";
import { ShieldCheck, FileText, ArrowLeft } from "lucide-react";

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
    <div className="min-h-screen w-full bg-[#FAF5EC] text-[#1A2126] pb-24 relative overflow-hidden">
      {/* StaticFlamingoBackground lagoon waves & sun halo matching live Android UI */}
      <svg
        aria-hidden="true"
        viewBox="0 0 430 900"
        preserveAspectRatio="xMidYMid slice"
        className="pointer-events-none fixed inset-0 w-full h-full z-0"
      >
        <path
          d="M0,510 C120,445 280,585 430,475 L430,900 L0,900 Z"
          fill="#D65A31"
          fillOpacity="0.055"
        />
        <path
          d="M0,660 C150,720 290,575 430,670 L430,900 L0,900 Z"
          fill="#1E5F8A"
          fillOpacity="0.055"
        />
        <path
          d="M0,785 C175,745 310,835 430,765 L430,900 L0,900 Z"
          fill="#E8789F"
          fillOpacity="0.065"
        />
        <circle cx="370" cy="190" r="46" fill="#D65A31" fillOpacity="0.06" />
        <circle
          cx="370"
          cy="190"
          r="64"
          fill="none"
          stroke="#D65A31"
          strokeOpacity="0.12"
          strokeWidth="1.2"
          strokeDasharray="6 8"
        />
      </svg>

      {/* DestinyTopBar with live Crimson Flamingo Logo + Calligraphic Signature Wordmark */}
      <header className="border-b border-[#E7DFD0] bg-[#FAF5EC]/90 backdrop-blur-xl sticky top-0 z-30">
        <div className="px-4 h-16 flex items-center justify-between gap-2">
          <Link href="/" className="flex items-center gap-2 shrink-0">
            <img
              src="/brand/destiny-logo.png"
              alt="DESTINY"
              className="w-8 h-8 rounded-full shadow-sm"
            />
            <img
              src="/brand/destiny-wordmark-light.png"
              alt="Destiny"
              className="h-9 w-auto"
            />
          </Link>
          <div className="flex items-center gap-1.5">
            <Link
              href="/privacy"
              className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
                activeTab === "privacy"
                  ? "bg-[#D65A31] text-white shadow-sm"
                  : "bg-white text-[#5D656B] border border-[#E7DFD0] hover:text-[#1A2126]"
              }`}
            >
              Privacy
            </Link>
            <Link
              href="/terms"
              className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
                activeTab === "terms"
                  ? "bg-[#D65A31] text-white shadow-sm"
                  : "bg-white text-[#5D656B] border border-[#E7DFD0] hover:text-[#1A2126]"
              }`}
            >
              Terms
            </Link>
          </div>
        </div>
      </header>

      <main className="relative z-10 px-4 py-6 space-y-4">
        <Link
          href="/"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#5D656B] hover:text-[#1A2126]"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to Destiny
        </Link>

        {/* Hero Card matching Warm Sand & Pink Flamingo FINZO */}
        <div className="p-5 bg-white rounded-3xl border border-[#E7DFD0] shadow-sm space-y-3">
          <div className="flex items-start justify-between gap-3">
            <div className="space-y-2">
              <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-[#FDE4D8] text-[#5A1E0A] text-[11px] font-bold uppercase tracking-wider">
                {activeTab === "privacy" ? (
                  <ShieldCheck className="w-3.5 h-3.5 text-[#D65A31]" />
                ) : (
                  <FileText className="w-3.5 h-3.5 text-[#D65A31]" />
                )}
                <span>{badge}</span>
              </div>
              <h1 className="text-2xl font-extrabold text-[#1A2126] tracking-tight leading-tight">
                {title}
              </h1>
            </div>
            <div className="w-16 h-16 shrink-0 rounded-2xl bg-[#FCE2EB] border border-[#E8789F]/35 p-1.5 flex items-center justify-center">
              <img
                src="/brand/finzo-flamingo.png"
                alt="FINZO Flamingo Mascot"
                className="w-full h-full object-contain"
              />
            </div>
          </div>

          <p className="text-xs text-[#5D656B] leading-relaxed">{subtitle}</p>

          <div className="pt-1 flex flex-wrap gap-2 text-[11px] font-semibold">
            <span className="px-2.5 py-1 rounded-full bg-[#DCEBF7] text-[#0C2E45]">
              Effective: {effectiveDate}
            </span>
            <span className="px-2.5 py-1 rounded-full bg-[#F4EDE0] text-[#1A2126]">
              App ID: com.viznu.destiny
            </span>
          </div>
        </div>

        <div className="space-y-3">
          {sections.map((section, idx) => (
            <section
              key={idx}
              className="p-4 bg-[#FFFCF6] rounded-2xl border border-[#E7DFD0] space-y-2"
            >
              <h2 className="text-sm font-extrabold text-[#1A2126]">{section.title}</h2>
              <ul className="space-y-1.5 text-xs text-[#5D656B] leading-relaxed list-disc pl-4">
                {section.items.map((item, i) => (
                  <li key={i}>{item}</li>
                ))}
              </ul>
            </section>
          ))}
        </div>

        <footer className="p-4 rounded-2xl bg-[#F4EDE0] border border-[#E7DFD0] text-[11px] text-[#5D656B] space-y-1.5">
          <p className="font-bold text-[#1A2126]">Contact &amp; Data Requests</p>
          <p>
            Questions, privacy inquiries, or deletion assistance can be submitted via{" "}
            <a
              href="https://github.com/Vishnu107-Dfury/Destiny/issues"
              target="_blank"
              rel="noreferrer"
              className="text-[#D65A31] font-semibold underline"
            >
              github.com/Vishnu107-Dfury/Destiny
            </a>{" "}
            or directly inside the Android app under Settings &rarr; Account &rarr; Delete Account.
          </p>
        </footer>
      </main>
    </div>
  );
}
