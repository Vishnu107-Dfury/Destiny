"use client";

import React, { useState } from "react";
import Link from "next/link";
import { ArrowLeft, ArrowRight, QrCode, ShieldCheck } from "lucide-react";
import { simplifyDebts } from "@/lib/settlement";
import { Expense } from "@/types";

export default function WebSettlementPage() {
  const members: Record<string, string> = {
    user_vishnu: "Vishnu Bharathi",
    user_priya: "Priya Sharma",
    user_rahul: "Rahul Varma",
    user_ananya: "Ananya Iyer",
  };

  const [expenses] = useState<Expense[]>([
    {
      id: "exp_1",
      tripId: "trip_ooty_demo",
      title: "Dinner at Shinkows",
      amount: 1840,
      currency: "INR",
      category: "Food",
      paidById: "user_vishnu",
      paidByName: "Vishnu Bharathi",
      date: "2026-11-16 19:30",
      splitMode: "equal",
      participantIds: ["user_vishnu", "user_priya", "user_rahul", "user_ananya"],
      shares: { user_vishnu: 460, user_priya: 460, user_rahul: 460, user_ananya: 460 },
    },
    {
      id: "exp_2",
      tripId: "trip_ooty_demo",
      title: "Highway Fuel & Fastag",
      amount: 2400,
      currency: "INR",
      category: "Petrol",
      paidById: "user_priya",
      paidByName: "Priya Sharma",
      date: "2026-11-16 14:00",
      splitMode: "equal",
      participantIds: ["user_vishnu", "user_priya", "user_rahul", "user_ananya"],
      shares: { user_vishnu: 600, user_priya: 600, user_rahul: 600, user_ananya: 600 },
    },
    {
      id: "exp_3",
      tripId: "trip_ooty_demo",
      title: "Botanical Garden Passes",
      amount: 360,
      currency: "INR",
      category: "Tickets",
      paidById: "user_rahul",
      paidByName: "Rahul Varma",
      date: "2026-11-16 11:30",
      splitMode: "equal",
      participantIds: ["user_vishnu", "user_priya", "user_rahul", "user_ananya"],
      shares: { user_vishnu: 90, user_priya: 90, user_rahul: 90, user_ananya: 90 },
    },
  ]);

  const transactions = simplifyDebts(members, expenses);

  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-20">
      <header className="border-b border-zinc-800/70 bg-[#09090b]/85 backdrop-blur-xl sticky top-0 z-40">
        <div className="px-4 h-16 flex items-center gap-3">
          <Link
            href="/dashboard"
            className="w-9 h-9 flex items-center justify-center rounded-xl bg-[#121217] border border-zinc-800 text-zinc-400 hover:text-white transition"
          >
            <ArrowLeft className="w-4 h-4" />
          </Link>
          <div>
            <h1 className="text-base font-bold text-white leading-tight">
              Trip Settlements & Balances
            </h1>
            <p className="text-[11px] text-zinc-400">
              Minimum-transfer debt simplification
            </p>
          </div>
        </div>
      </header>

      <main className="px-4 py-6 space-y-5">
        <div className="p-4 rounded-2xl bg-violet-500/10 border border-violet-500/25 flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-[#a78bfa]/20 border border-[#a78bfa]/40 text-[#c4b5fd] flex items-center justify-center shrink-0">
            <ShieldCheck className="w-4 h-4" />
          </div>
          <p className="text-xs text-zinc-300 leading-relaxed">
            <span className="font-bold text-white">Zero Debt Friction:</span> Computes direct person-to-person settlements initiated through NPCI UPI.
          </p>
        </div>

        <div className="space-y-3">
          <h2 className="text-xs font-bold uppercase tracking-wider text-zinc-400">
            Required Settlements ({transactions.length})
          </h2>

          {transactions.map((tx, idx) => (
            <div
              key={idx}
              className="p-4 rounded-2xl obsidian-card border border-zinc-800/80 space-y-3"
            >
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-xl bg-violet-500/15 border border-violet-500/30 flex items-center justify-center font-bold text-sm text-[#c4b5fd] shrink-0">
                    {tx.fromUserName[0]}
                  </div>
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5 flex-wrap text-sm font-bold text-white">
                      <span>{tx.fromUserName}</span>
                      <ArrowRight className="w-3.5 h-3.5 text-zinc-500" />
                      <span>{tx.toUserName}</span>
                    </div>
                    <p className="text-[11px] text-zinc-400 mt-0.5">
                      Status:{" "}
                      <span className="font-semibold text-amber-300">
                        Pending Confirmation
                      </span>
                    </p>
                  </div>
                </div>

                <div className="text-right shrink-0">
                  <div className="text-[10px] text-zinc-500 uppercase tracking-wider font-semibold">
                    Owed
                  </div>
                  <div className="text-lg font-bold font-mono text-[#34d399]">
                    ₹{tx.amount.toLocaleString()}
                  </div>
                </div>
              </div>

              <a
                href={tx.upiUri}
                target="_blank"
                rel="noreferrer"
                className="w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-[#a78bfa] hover:bg-[#c4b5fd] text-[#0a0012] text-xs font-bold transition"
              >
                <QrCode className="w-3.5 h-3.5" />
                Pay via UPI
              </a>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
