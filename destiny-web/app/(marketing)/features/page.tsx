import Link from "next/link";
import {
  Wallet,
  MapPin,
  CloudSun,
  Sparkles,
  Navigation,
  QrCode,
  ArrowRight,
} from "lucide-react";

const features = [
  {
    icon: Wallet,
    title: "Multi-Mode Ledger & UPI Settlement",
    desc: "Split equally, by percentage, exact amounts, or custom shares. Settle in one tap via GPay, PhonePe, and Paytm with zero math debt cycles.",
    color: "text-[#a78bfa] bg-violet-500/10 border-violet-500/25",
  },
  {
    icon: Sparkles,
    title: "AI Itinerary Studio",
    desc: "Powered by Gemini 2.5 Flash. Get realistic day-wise schedules curated around opening hours, scenic driving time, and live local weather.",
    color: "text-amber-300 bg-amber-500/10 border-amber-500/25",
  },
  {
    icon: Navigation,
    title: "Opt-In Live Journey Telemetry",
    desc: "Visible foreground GPS tracking showing group speed, live ETAs, distance countdowns, and real-time transit state without hidden tracking.",
    color: "text-[#34d399] bg-emerald-500/10 border-emerald-500/25",
  },
  {
    icon: CloudSun,
    title: "Weather Intelligence",
    desc: "Destination forecasts paired with FINZO reactions. Instant alerts when rain is forecasted so your crew switches to indoor culinary highlights.",
    color: "text-sky-300 bg-sky-500/10 border-sky-500/25",
  },
  {
    icon: MapPin,
    title: "Destination Highlights",
    desc: "Hand-curated local places, famous foods, artisan crafts, and experiences. Add items straight into your group itinerary with one tap.",
    color: "text-purple-300 bg-purple-500/10 border-purple-500/25",
  },
  {
    icon: QrCode,
    title: "Instant Group Invites",
    desc: "Share high-resolution QR codes, six-character room codes, or instant WhatsApp invite links to bring companions aboard in seconds.",
    color: "text-rose-300 bg-rose-500/10 border-rose-500/25",
  },
];

export default function FeaturesPage() {
  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-16">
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
          <div className="flex items-center gap-3">
            <Link href="/about" className="text-xs font-medium text-zinc-400 hover:text-white">
              About
            </Link>
            <Link href="/finzo" className="text-xs font-medium text-zinc-400 hover:text-white">
              FINZO
            </Link>
            <Link
              href="/auth"
              className="px-3.5 py-1.5 bg-[#a78bfa] text-[#0a0012] rounded-xl text-xs font-bold hover:bg-[#c4b5fd] transition"
            >
              Get Started
            </Link>
          </div>
        </div>
      </header>

      <main className="px-4 py-8 space-y-6">
        <div className="space-y-2">
          <span className="text-[11px] font-bold uppercase tracking-widest text-[#a78bfa]">
            Platform Capabilities
          </span>
          <h1 className="text-2xl font-bold text-white tracking-tight">
            Everything Your Crew Needs
          </h1>
          <p className="text-xs text-zinc-400 leading-relaxed">
            Not just an expense splitter. Destiny is a full-stack group travel operating system designed with precision in darkness.
          </p>
        </div>

        <div className="grid gap-3.5">
          {features.map((f, i) => (
            <div key={i} className="p-4 obsidian-card rounded-2xl border border-zinc-800/80 space-y-2.5">
              <div className={`w-10 h-10 rounded-xl border flex items-center justify-center ${f.color}`}>
                <f.icon className="w-5 h-5" />
              </div>
              <h2 className="text-sm font-bold text-white">{f.title}</h2>
              <p className="text-zinc-400 text-xs leading-relaxed">{f.desc}</p>
            </div>
          ))}
        </div>

        <div className="obsidian-card-glow p-6 rounded-2xl border border-violet-500/30 text-center space-y-3">
          <h2 className="text-base font-bold text-white">Ready for seamless group travel?</h2>
          <p className="text-xs text-zinc-400">Open the web hub or install the native Android app.</p>
          <Link
            href="/auth"
            className="inline-flex items-center gap-2 px-5 py-2.5 bg-[#a78bfa] text-[#0a0012] font-bold text-xs rounded-xl hover:bg-[#c4b5fd] transition"
          >
            Launch Destiny Free <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </main>
    </div>
  );
}
