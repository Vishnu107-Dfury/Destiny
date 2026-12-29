"use client";

import React, { useState } from "react";
import Link from "next/link";
import { 
  ArrowLeft, 
  Wallet, 
  Plus, 
  Share2, 
  Sparkles, 
  ArrowUpRight, 
  ArrowDownLeft, 
  DollarSign, 
  Check, 
  QrCode 
} from "lucide-react";

export default function SharedWalletPage() {
  const [curr, setCurr] = useState<"INR" | "USD">("INR");
  const [showFinzoTip, setShowFinzoTip] = useState(true);

  const rate = curr === "INR" ? 1 : 0.012;
  const symbol = curr === "INR" ? "₹" : "$";

  const totalSpend = 4600;
  const targetBudget = 24000;
  const remaining = targetBudget - totalSpend;

  const splits = [
    { id: "e1", title: "Dinner at Shinkows", payer: "Vishnu Bharathi", amount: 1840, category: "Food", time: "4 hours ago" },
    { id: "e2", title: "Highway Fuel & Fastag", payer: "Priya Sharma", amount: 2400, category: "Petrol", time: "8 hours ago" },
    { id: "e3", title: "Botanical Garden Passes", payer: "Rahul Varma", amount: 360, category: "Tickets", time: "12 hours ago" },
  ];

  const debts = [
    { from: "Rahul Varma", to: "Priya Sharma", amount: 790 },
    { from: "Ananya Iyer", to: "Priya Sharma", amount: 460 },
    { from: "Ananya Iyer", to: "Vishnu Bharathi", amount: 690 },
  ];

  return (
    <div className="min-h-screen bg-background text-on-surface flex flex-col font-body">
      {/* Fixed Header */}
      <header className="sticky top-0 z-50 bg-surface/80 backdrop-blur-xl border-b border-outline-variant px-6 h-16 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <Link href="/dashboard" className="p-2 text-on-surface-variant hover:text-on-surface rounded-xl hover:bg-surface-container transition">
            <ArrowLeft className="w-5 h-5" />
          </Link>
          <img src="/brand/destiny-logo.png" alt="Logo" className="h-7 w-auto" />
          <div>
            <span className="text-[10px] tracking-widest uppercase font-semibold text-primary font-headline">Destiny Wallet</span>
            <h1 className="text-sm font-bold text-on-surface leading-none">Ooty Road Trip 2026</h1>
          </div>
        </div>

        {/* Currency Switcher Pill matching Stitch */}
        <div className="flex items-center bg-surface-container-high p-1 rounded-full border border-outline-variant">
          <button
            onClick={() => setCurr("INR")}
            className={`px-3 py-1 rounded-full text-xs font-semibold transition ${
              curr === "INR" ? "bg-primary text-on-primary shadow-sm" : "text-on-surface-variant hover:text-on-surface"
            }`}
          >
            INR (₹)
          </button>
          <button
            onClick={() => setCurr("USD")}
            className={`px-3 py-1 rounded-full text-xs font-semibold transition ${
              curr === "USD" ? "bg-primary text-on-primary shadow-sm" : "text-on-surface-variant hover:text-on-surface"
            }`}
          >
            USD ($)
          </button>
        </div>
      </header>

      <main className="max-w-4xl mx-auto w-full px-6 py-8 space-y-6">
        {/* FINZO Assistant Tip Card matching Stitch design */}
        {showFinzoTip && (
          <div className="obsidian-card rounded-2xl p-4 flex items-center gap-4 relative">
            <div className="relative shrink-0 w-14 h-14 flex items-center justify-center">
              <div className="absolute inset-0 bg-primary/20 rounded-full blur-md" />
              <img src="/brand/finzo-flamingo.png" alt="Finzo" className="relative w-12 h-12 object-contain" />
            </div>
            <div className="flex-1 pr-6">
              <div className="flex items-center gap-2 mb-1">
                <span className="text-[10px] uppercase font-bold tracking-wider text-primary font-label bg-primary/10 px-1.5 py-0.5 rounded">
                  FINZO Travel AI
                </span>
                <span className="text-[11px] text-tertiary flex items-center gap-0.5">
                  <Sparkles className="w-3 h-3" /> Tip
                </span>
              </div>
              <p className="text-xs text-on-surface leading-snug">
                Vishnu, you're owed <span className="font-semibold text-tertiary font-mono">+{symbol}{(690 * rate).toFixed(0)}</span> from Ananya. Settling now keeps the group kitty perfectly balanced!
              </p>
            </div>
            <button
              onClick={() => setShowFinzoTip(false)}
              className="absolute top-3 right-3 text-on-surface-variant hover:text-on-surface text-xs"
            >
              ✕
            </button>
          </div>
        )}

        {/* Total Spend Bento Card */}
        <div className="obsidian-card-glow rounded-3xl p-6">
          <div className="flex items-start justify-between">
            <div>
              <span className="text-xs font-medium uppercase tracking-wider text-on-surface-variant font-label">
                Total Shared Spend
              </span>
              <div className="flex items-baseline gap-2 mt-1">
                <span className="text-3xl font-extrabold text-on-surface font-headline font-mono">
                  {symbol}{(totalSpend * rate).toLocaleString()}
                </span>
                <span className="text-xs text-on-surface-variant">/ {splits.length} transactions</span>
              </div>
            </div>

            <div className="text-right">
              <span className="text-xs text-on-surface-variant uppercase font-label">Kitty Budget</span>
              <p className="text-sm font-bold text-primary font-mono mt-0.5">
                {symbol}{(targetBudget * rate).toLocaleString()}
              </p>
            </div>
          </div>

          <div className="mt-5">
            <div className="h-2.5 w-full bg-surface-container-high rounded-full overflow-hidden">
              <div 
                className="h-full bg-gradient-to-r from-primary to-tertiary rounded-full" 
                style={{ width: `${(totalSpend / targetBudget) * 100}%` }} 
              />
            </div>
            <div className="flex justify-between items-center text-xs text-on-surface-variant mt-2 font-mono">
              <span>{Math.round((totalSpend / targetBudget) * 100)}% utilized</span>
              <span className="text-tertiary font-semibold">
                {symbol}{(remaining * rate).toLocaleString()} remaining
              </span>
            </div>
          </div>
        </div>

        {/* Debt Simplification & 1-Tap UPI Settlements */}
        <div className="obsidian-card rounded-3xl p-6">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-bold text-on-surface font-headline">Optimized Debt Settlement</h2>
              <p className="text-xs text-on-surface-variant">Simplified down to 3 transfers using greedy matching</p>
            </div>
            <Link
              href="/trips/trip_ooty_demo/settlement"
              className="text-xs font-semibold text-primary hover:underline flex items-center gap-1"
            >
              View Full Matrix <ArrowUpRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="divide-y divide-outline-variant/60">
            {debts.map((d, i) => (
              <div key={i} className="py-3 flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-surface-container-high border border-outline-variant text-primary text-xs font-bold flex items-center justify-center font-mono">
                    {d.from.split(" ").map(n => n[0]).join("")}
                  </div>
                  <div>
                    <p className="text-xs font-bold text-on-surface">{d.from} → {d.to}</p>
                    <span className="text-[11px] text-on-surface-variant font-mono">
                      Owes {symbol}{(d.amount * rate).toFixed(0)}
                    </span>
                  </div>
                </div>

                <a
                  href={`upi://pay?pa=destiny.travel@upi&pn=${encodeURIComponent(d.to)}&am=${d.amount}&cu=INR`}
                  className="px-3 py-1.5 rounded-xl bg-primary/10 border border-primary/30 text-primary text-xs font-bold hover:bg-primary hover:text-on-primary transition flex items-center gap-1.5"
                >
                  <QrCode className="w-3.5 h-3.5" /> Pay via UPI
                </a>
              </div>
            ))}
          </div>
        </div>

        {/* Recent Transactions */}
        <div className="obsidian-card rounded-3xl p-6">
          <h2 className="text-base font-bold text-on-surface mb-4 font-headline">Recent Shared Expenses</h2>
          <div className="space-y-3">
            {splits.map((s) => (
              <div key={s.id} className="p-4 rounded-2xl bg-surface-container border border-outline-variant flex items-center justify-between">
                <div>
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-xs font-bold text-on-surface">{s.title}</span>
                    <span className="text-[10px] uppercase font-bold px-2 py-0.5 rounded bg-surface-container-high text-on-surface-variant font-label">
                      {s.category}
                    </span>
                  </div>
                  <p className="text-[11px] text-on-surface-variant">Paid by {s.payer} • {s.time}</p>
                </div>
                <span className="text-sm font-bold font-mono text-on-surface">
                  {symbol}{(s.amount * rate).toLocaleString()}
                </span>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
