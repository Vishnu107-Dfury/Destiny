import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export default function AnalyticsPage() {
  const categories = [
    { name: "Petrol / Tolls", amount: 2400, pct: 52, color: "bg-[#34d399]" },
    { name: "Food & Dining", amount: 1840, pct: 40, color: "bg-[#a78bfa]" },
    { name: "Tickets & Passes", amount: 360, pct: 8, color: "bg-amber-400" },
  ];

  const members = [
    { name: "Priya Sharma", paid: 2400, share: 1150, net: "+1250" },
    { name: "Vishnu Bharathi", paid: 1840, share: 1150, net: "+690" },
    { name: "Rahul Varma", paid: 360, share: 1150, net: "-790" },
    { name: "Ananya Iyer", paid: 0, share: 1150, net: "-1150" },
  ];

  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-20">
      <header className="border-b border-zinc-800/70 bg-[#09090b]/85 backdrop-blur-xl sticky top-0 z-40">
        <div className="px-4 h-16 flex items-center gap-3">
          <Link
            href="/dashboard"
            className="w-9 h-9 flex items-center justify-center text-zinc-400 hover:text-white rounded-xl bg-[#121217] border border-zinc-800 transition"
          >
            <ArrowLeft className="w-4 h-4" />
          </Link>
          <div>
            <h1 className="font-bold text-base text-white leading-tight">
              Trip Analytics & Insights
            </h1>
            <p className="text-[11px] text-zinc-400">Ooty Road Trip 2026</p>
          </div>
        </div>
      </header>

      <main className="px-4 py-6 space-y-5">
        <div className="grid grid-cols-1 gap-3.5">
          <div className="p-4 obsidian-card-glow rounded-2xl border border-violet-500/25">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-zinc-400">
              Total Spent
            </span>
            <p className="text-2xl font-bold text-white mt-1">₹4,600</p>
            <span className="text-xs text-[#34d399] font-semibold mt-1 inline-block">
              19% of ₹24,000 budget
            </span>
          </div>

          <div className="grid grid-cols-2 gap-3.5">
            <div className="p-4 obsidian-card rounded-2xl border border-zinc-800/80">
              <span className="text-[11px] font-semibold uppercase tracking-wider text-zinc-400">
                Daily Burn Rate
              </span>
              <p className="text-lg font-bold text-white mt-1">₹3,066/day</p>
              <span className="text-[11px] text-zinc-500 mt-1 inline-block">
                Limit: ₹6,000
              </span>
            </div>

            <div className="p-4 obsidian-card rounded-2xl border border-zinc-800/80">
              <span className="text-[11px] font-semibold uppercase tracking-wider text-zinc-400">
                Budget Health
              </span>
              <p className="text-lg font-bold text-[#a78bfa] mt-1">On Track</p>
              <span className="text-[11px] text-[#34d399] font-semibold mt-1 inline-block">
                Save est. ₹4,200
              </span>
            </div>
          </div>
        </div>

        <div className="p-5 obsidian-card rounded-2xl border border-zinc-800/80">
          <h2 className="text-sm font-bold text-white mb-4">
            Expense Breakdown by Category
          </h2>
          <div className="space-y-4">
            {categories.map((c, i) => (
              <div key={i}>
                <div className="flex justify-between text-xs font-semibold mb-1.5">
                  <span className="text-zinc-300">{c.name}</span>
                  <span className="text-white font-mono">
                    ₹{c.amount} ({c.pct}%)
                  </span>
                </div>
                <div className="h-2.5 w-full bg-[#18181f] rounded-full overflow-hidden border border-zinc-800/80">
                  <div
                    className={`h-full ${c.color} rounded-full`}
                    style={{ width: `${c.pct}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="p-5 obsidian-card rounded-2xl border border-zinc-800/80">
          <h2 className="text-sm font-bold text-white mb-4">
            Member Contribution Ledger
          </h2>
          <div className="divide-y divide-zinc-800/80">
            {members.map((m, i) => (
              <div key={i} className="py-3.5 flex items-center justify-between">
                <div>
                  <p className="font-semibold text-sm text-white">{m.name}</p>
                  <p className="text-[11px] text-zinc-400">
                    Paid ₹{m.paid} • Fair Share ₹{m.share}
                  </p>
                </div>
                <span
                  className={`text-xs font-bold font-mono ${
                    m.net.startsWith("+") ? "text-[#34d399]" : "text-rose-400"
                  }`}
                >
                  {m.net.startsWith("+")
                    ? `Gets back ₹${m.net.slice(1)}`
                    : `Owes ₹${m.net.slice(1)}`}
                </span>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
