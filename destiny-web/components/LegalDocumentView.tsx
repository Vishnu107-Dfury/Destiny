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
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-24">
      <header className="border-b border-zinc-800/70 bg-[#09090b]/85 backdrop-blur-xl sticky top-0 z-50">
        <div className="px-4 h-16 flex items-center justify-between">
          <Link href="/" className="flex items-center gap-2 font-bold text-base text-white tracking-tight">
            <img
              src="/stitch/destiny_logo.png"
              alt="Destiny"
              className="w-7 h-7 rounded-lg object-cover ring-1 ring-violet-500/40"
            />
            <span>DESTINY</span>
          </Link>
          <div className="flex items-center gap-2">
            <Link
              href="/privacy"
              className={`px-2.5 py-1 rounded-lg text-xs font-semibold transition ${
                activeTab === "privacy"
                  ? "bg-violet-500/20 text-[#c4b5fd] border border-violet-500/40"
                  : "text-zinc-400 hover:text-white"
              }`}
            >
              Privacy
            </Link>
            <Link
              href="/terms"
              className={`px-2.5 py-1 rounded-lg text-xs font-semibold transition ${
                activeTab === "terms"
                  ? "bg-violet-500/20 text-[#c4b5fd] border border-violet-500/40"
                  : "text-zinc-400 hover:text-white"
              }`}
            >
              Terms
            </Link>
          </div>
        </div>
      </header>

      <main className="px-4 py-6 space-y-5">
        <Link
          href="/"
          className="inline-flex items-center gap-1.5 text-xs font-medium text-zinc-400 hover:text-white"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to Destiny
        </Link>

        <div className="p-5 obsidian-card rounded-2xl border border-violet-500/25 space-y-2.5">
          <div className="flex items-center gap-2 text-[#a78bfa]">
            {activeTab === "privacy" ? (
              <ShieldCheck className="w-4 h-4" />
            ) : (
              <FileText className="w-4 h-4" />
            )}
            <span className="text-[11px] font-bold uppercase tracking-widest">{badge}</span>
          </div>
          <h1 className="text-2xl font-bold text-white tracking-tight">{title}</h1>
          <p className="text-xs text-zinc-400 leading-relaxed">{subtitle}</p>
          <div className="pt-1 flex flex-wrap gap-2 text-[11px] text-zinc-400">
            <span className="px-2.5 py-1 rounded-full bg-zinc-900 border border-zinc-800">
              Effective: {effectiveDate}
            </span>
            <span className="px-2.5 py-1 rounded-full bg-zinc-900 border border-zinc-800">
              App ID: com.viznu.destiny
            </span>
          </div>
        </div>

        <div className="space-y-3.5">
          {sections.map((section, idx) => (
            <section
              key={idx}
              className="p-4 obsidian-card rounded-2xl border border-zinc-800/80 space-y-2"
            >
              <h2 className="text-sm font-bold text-white">{section.title}</h2>
              <ul className="space-y-1.5 text-xs text-zinc-300 leading-relaxed list-disc pl-4">
                {section.items.map((item, i) => (
                  <li key={i}>{item}</li>
                ))}
              </ul>
            </section>
          ))}
        </div>

        <footer className="p-4 rounded-2xl bg-zinc-900/60 border border-zinc-800/70 text-[11px] text-zinc-400 space-y-1.5">
          <p className="font-semibold text-zinc-200">Contact &amp; Data Requests</p>
          <p>
            Questions, privacy inquiries, or deletion assistance can be submitted via our repository at{" "}
            <a
              href="https://github.com/Vishnu107-Dfury/Destiny/issues"
              target="_blank"
              rel="noreferrer"
              className="text-[#a78bfa] underline"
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
