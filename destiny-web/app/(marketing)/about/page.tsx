import Link from "next/link";
import { FinzoHero } from "@/components/FinzoHero";
import { Compass, Sparkles, ArrowRight } from "lucide-react";

export default function AboutPage() {
  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-16">
      <header className="border-b border-zinc-800/70 bg-[#09090b]/85 backdrop-blur-xl sticky top-0 z-50">
        <div className="px-4 h-16 flex items-center justify-between">
          <Link href="/" className="flex items-center gap-2 font-bold text-base text-white tracking-tight">
            <img
              src="/brand/destiny-logo.png"
              alt="Destiny"
              className="w-7 h-7 rounded-lg object-cover ring-1 ring-violet-500/40"
            />
            <span>DESTINY</span>
          </Link>
          <div className="flex items-center gap-3">
            <Link href="/features" className="text-xs font-medium text-zinc-400 hover:text-white">
              Features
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
            About Destiny
          </span>
          <h1 className="text-2xl font-bold text-white tracking-tight">
            Group Travel Without the Chaos
          </h1>
          <p className="text-xs text-zinc-400 leading-relaxed">
            Built from the ground up to turn fragmented chats, spreadsheet math, and awkward money conversations into seamless adventures.
          </p>
        </div>

        <div className="grid gap-4">
          <div className="p-5 obsidian-card rounded-2xl border border-zinc-800/80 space-y-2">
            <div className="w-10 h-10 rounded-xl bg-violet-500/15 border border-violet-500/25 flex items-center justify-center text-[#a78bfa]">
              <Compass className="w-5 h-5" />
            </div>
            <h2 className="text-base font-bold text-white">Our Mission</h2>
            <p className="text-xs text-zinc-400 leading-relaxed">
              Empower friends and families to explore with zero logistical friction. Travel should be about memories and scenic routes — never about who owes ₹340 for toll passes.
            </p>
          </div>

          <div className="p-5 obsidian-card rounded-2xl border border-zinc-800/80 space-y-2">
            <div className="w-10 h-10 rounded-xl bg-emerald-500/15 border border-emerald-500/25 flex items-center justify-center text-[#34d399]">
              <Sparkles className="w-5 h-5" />
            </div>
            <h2 className="text-base font-bold text-white">Intelligence & Personality</h2>
            <p className="text-xs text-zinc-400 leading-relaxed">
              Cutting-edge Gemini travel intelligence paired with FINZO, an expressive pink flamingo mascot who monitors group budgets and adapts guidance to live weather.
            </p>
          </div>
        </div>

        <div className="obsidian-card-glow p-5 rounded-2xl border border-violet-500/30 flex flex-col items-center text-center gap-4">
          <div className="w-28 h-28 flex-shrink-0">
            <FinzoHero />
          </div>
          <div className="space-y-2">
            <h2 className="text-base font-bold text-white">Designed for Indian & Global Road Trips</h2>
            <p className="text-xs text-zinc-400 leading-relaxed">
              Instant NPCI UPI deep-links, multi-day AI itinerary generation, and real-time group ledgers.
            </p>
            <Link
              href="/auth"
              className="inline-flex items-center gap-2 text-xs text-[#a78bfa] font-bold hover:text-[#c4b5fd]"
            >
              Create your first trip <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}
