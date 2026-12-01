import Link from "next/link";
import { FinzoHero } from "@/components/FinzoHero";
import { Sparkles, ArrowRight } from "lucide-react";

const moods = [
  { emoji: "🦈😎", name: "Sunny & Chill", desc: "Solar visor deployed when weather is clear and ideal for scenic viewpoints." },
  { emoji: "🦈🌧", name: "Rainy & Alert", desc: "Watches the horizon and recommends cozy indoor culinary stops when showers hit." },
  { emoji: "🦈🥳", name: "Celebrating", desc: "Triggered whenever all group debts settle or your trip countdown reaches zero." },
  { emoji: "🦈🎯", name: "Focused Navigator", desc: "Active during live highway transit, tracking pace and route ETAs." },
  { emoji: "🦈😴", name: "Sleeping & Resting", desc: "Appears during transit pauses or late-night rest stops to remind you to recharge." },
  { emoji: "🦈🤔", name: "Curious Advisor", desc: "Analyzes spending pace and surfaces AI money-saving insights." },
];

export default function MeetFinzoPage() {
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
        <div className="text-center space-y-3">
          <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-violet-500/15 border border-violet-500/30 text-[#c4b5fd] text-[10px] font-bold uppercase tracking-wider">
            <Sparkles className="w-3 h-3" /> Official Co-Pilot
          </div>
          <h1 className="text-3xl font-bold text-white tracking-tight">Meet FINZO</h1>
          <p className="text-xs text-zinc-400 leading-relaxed">
            Your weather-adaptive AI travel mascot keeping your group synced, hydrated, and on budget.
          </p>
        </div>

        <div className="flex justify-center py-2">
          <div className="w-44 h-44 relative drop-shadow-[0_0_24px_rgba(167,139,250,0.35)]">
            <FinzoHero />
          </div>
        </div>

        <div className="space-y-3">
          <h2 className="text-sm font-bold uppercase tracking-wider text-zinc-400">
            Expressive Travel Modes
          </h2>
          <div className="grid gap-3">
            {moods.map((m, i) => (
              <div key={i} className="p-4 obsidian-card rounded-2xl border border-zinc-800/80 flex gap-3.5 items-start">
                <span className="text-2xl p-2.5 bg-[#18181f] border border-zinc-800 rounded-xl shrink-0">
                  {m.emoji}
                </span>
                <div>
                  <h3 className="font-bold text-sm text-white mb-0.5">{m.name}</h3>
                  <p className="text-zinc-400 text-xs leading-relaxed">{m.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="obsidian-card-glow p-5 rounded-2xl border border-violet-500/30 text-center space-y-3">
          <h2 className="text-base font-bold text-white">FINZO on Your Android Home Screen</h2>
          <p className="text-zinc-400 text-xs leading-relaxed">
            Destiny&apos;s Jetpack Glance widget surfaces FINZO&apos;s daily travel mood, trip countdown, and wallet balance.
          </p>
          <Link
            href="/auth"
            className="inline-flex items-center gap-2 px-5 py-2.5 bg-[#a78bfa] text-[#0a0012] font-bold text-xs rounded-xl hover:bg-[#c4b5fd] transition"
          >
            Travel with FINZO <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </main>
    </div>
  );
}
