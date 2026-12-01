import Link from "next/link";
import { UserPlus, Sparkles, Navigation, ArrowRight } from "lucide-react";

const steps = [
  {
    step: "01",
    title: "Create Trip & Invite Your Crew",
    desc: "Set dates, starting budget, and destination. Share a 6-character room code or QR code to assemble your crew in seconds.",
    icon: UserPlus,
  },
  {
    step: "02",
    title: "Generate AI Itinerary & Explore",
    desc: "Let Gemini and FINZO build a day-wise plan with realistic travel buffers, local dining, and weather-adaptive guidance.",
    icon: Sparkles,
  },
  {
    step: "03",
    title: "Hit the Road & Settle in One Tap",
    desc: "Opt-in live GPS telemetry tracks progress together. Log shared receipts and settle balances cleanly via UPI.",
    icon: Navigation,
  },
];

export default function HowItWorksPage() {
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
            <Link href="/features" className="text-xs font-medium text-zinc-400 hover:text-white">
              Features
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
            Workflow
          </span>
          <h1 className="text-2xl font-bold text-white tracking-tight">How Destiny Works</h1>
          <p className="text-xs text-zinc-400 leading-relaxed">
            Three streamlined steps to coordinate group adventures from planning to settlement.
          </p>
        </div>

        <div className="space-y-3.5">
          {steps.map((s, i) => (
            <div key={i} className="p-5 obsidian-card rounded-2xl border border-zinc-800/80 space-y-3">
              <div className="flex items-center gap-3">
                <span className="text-lg font-bold text-[#a78bfa] font-mono">{s.step}</span>
                <div className="w-9 h-9 rounded-xl bg-violet-500/15 border border-violet-500/25 flex items-center justify-center text-[#c4b5fd]">
                  <s.icon className="w-4 h-4" />
                </div>
              </div>
              <h2 className="text-sm font-bold text-white">{s.title}</h2>
              <p className="text-zinc-400 text-xs leading-relaxed">{s.desc}</p>
            </div>
          ))}
        </div>

        <div className="pt-2">
          <Link
            href="/auth"
            className="w-full inline-flex justify-center items-center gap-2 px-6 py-3 bg-[#a78bfa] text-[#0a0012] font-bold text-sm rounded-xl hover:bg-[#c4b5fd] transition"
          >
            Start Your Journey Now <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </main>
    </div>
  );
}
