import Link from "next/link";
import { ArrowRight } from "lucide-react";

const previews = [
  {
    title: "Trip Hub & Dashboard",
    client: "Android & Web",
    desc: "Mission control showing active trip countdown, group kitty health bar, member list, and instant quick-actions.",
    href: "/dashboard",
  },
  {
    title: "Split Wizard & Settlement Hub",
    client: "Android & Web",
    desc: "4 split modes (Equal, Percentage, Exact, Shares) with NPCI-compliant UPI Intent links for 0-math debt settlements.",
    href: "/wallet",
  },
  {
    title: "AI Smart Itinerary Studio",
    client: "Android & Web",
    desc: "Day-by-day scheduled activities, time slots, estimated expenses, and route sequencing tuned to destination weather.",
    href: "/planner",
  },
  {
    title: "Live Navigation & Radar",
    client: "Android & Web",
    desc: "Turn-by-turn waypoints, route telemetry, and active weather radar overlays.",
    href: "/navigation",
  },
];

export default function PreviewsPage() {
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
            Obsidian Violet UI
          </span>
          <h1 className="text-2xl font-bold text-white tracking-tight">Product Previews</h1>
          <p className="text-xs text-zinc-400 leading-relaxed">
            Unified high-contrast dark interface across native Android and responsive web.
          </p>
        </div>

        <div className="grid gap-3.5">
          {previews.map((p, i) => (
            <Link
              key={i}
              href={p.href}
              className="p-5 obsidian-card rounded-2xl border border-zinc-800/80 hover:border-violet-500/40 transition block space-y-2"
            >
              <span className="text-[10px] font-bold uppercase tracking-wider px-2.5 py-1 bg-violet-500/15 border border-violet-500/25 text-[#c4b5fd] rounded-full inline-block">
                {p.client}
              </span>
              <h2 className="text-sm font-bold text-white">{p.title}</h2>
              <p className="text-zinc-400 text-xs leading-relaxed">{p.desc}</p>
            </Link>
          ))}
        </div>

        <Link
          href="/auth"
          className="w-full inline-flex justify-center items-center gap-2 px-6 py-3 bg-[#a78bfa] text-[#0a0012] font-bold text-sm rounded-xl hover:bg-[#c4b5fd] transition"
        >
          Open Destiny Web Hub <ArrowRight className="w-4 h-4" />
        </Link>
      </main>
    </div>
  );
}
