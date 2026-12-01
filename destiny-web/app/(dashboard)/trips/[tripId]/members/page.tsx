"use client";

import { useState } from "react";
import Link from "next/link";
import { ArrowLeft, QrCode, Share2, Crown, Check } from "lucide-react";

export default function MembersPage() {
  const [copied, setCopied] = useState(false);
  const inviteCode = "OOTY2026";

  const members = [
    { name: "Vishnu Bharathi", email: "vishnu@destiny.app", role: "Trip Leader", isOwner: true, avatar: "VB" },
    { name: "Priya Sharma", email: "priya@gmail.com", role: "Navigator", isOwner: false, avatar: "PS" },
    { name: "Rahul Varma", email: "rahul@gmail.com", role: "Treasurer", isOwner: false, avatar: "RV" },
    { name: "Ananya Iyer", email: "ananya@gmail.com", role: "Food & Explorer", isOwner: false, avatar: "AI" },
  ];

  const handleCopy = () => {
    navigator.clipboard.writeText(inviteCode);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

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
              Travel Companions & Roles
            </h1>
            <p className="text-[11px] text-zinc-400">Ooty Road Trip 2026 • 4 Active</p>
          </div>
        </div>
      </header>

      <main className="px-4 py-6 space-y-5">
        <div className="p-5 obsidian-card-glow rounded-2xl border border-violet-500/30 space-y-4">
          <div>
            <span className="text-[10px] font-bold uppercase tracking-wider text-[#a78bfa]">
              Crew Passcode
            </span>
            <h2 className="text-2xl font-bold text-white mt-0.5 font-mono tracking-wider">
              {inviteCode}
            </h2>
            <p className="text-zinc-400 text-xs mt-1">
              Share this code or link with companions to join the trip ledger.
            </p>
          </div>
          <div className="flex gap-2.5">
            <button
              onClick={handleCopy}
              className="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 bg-[#18181f] border border-zinc-700/80 text-zinc-200 text-xs font-bold rounded-xl hover:bg-zinc-800 transition"
            >
              {copied ? (
                <Check className="w-3.5 h-3.5 text-[#34d399]" />
              ) : (
                <Share2 className="w-3.5 h-3.5 text-zinc-400" />
              )}
              {copied ? "Copied!" : "Copy Code"}
            </button>
            <button
              onClick={() =>
                alert("Invite link copied to clipboard: https://destiny.app/join/OOTY2026")
              }
              className="flex-1 flex items-center justify-center gap-2 px-4 py-2.5 bg-[#a78bfa] text-[#0a0012] text-xs font-bold rounded-xl hover:bg-[#c4b5fd] transition"
            >
              <QrCode className="w-3.5 h-3.5" /> Share QR
            </button>
          </div>
        </div>

        <div className="p-5 obsidian-card rounded-2xl border border-zinc-800/80">
          <h2 className="text-sm font-bold text-white mb-4">Active Crew Members</h2>
          <div className="divide-y divide-zinc-800/80">
            {members.map((m, i) => (
              <div key={i} className="py-3.5 flex items-center justify-between gap-2">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-xl bg-violet-500/15 border border-violet-500/30 text-[#c4b5fd] font-bold text-xs flex items-center justify-center shrink-0">
                    {m.avatar}
                  </div>
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5">
                      <p className="font-semibold text-sm text-white truncate">{m.name}</p>
                      {m.isOwner && (
                        <span className="inline-flex items-center gap-1 text-[10px] font-bold px-2 py-0.5 bg-amber-500/15 border border-amber-500/30 text-amber-300 rounded-full shrink-0">
                          <Crown className="w-2.5 h-2.5" /> Host
                        </span>
                      )}
                    </div>
                    <p className="text-[11px] text-zinc-400 truncate">{m.email}</p>
                  </div>
                </div>
                <span className="text-[11px] font-semibold px-2.5 py-1 bg-[#18181f] border border-zinc-800 text-zinc-300 rounded-lg shrink-0">
                  {m.role}
                </span>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
