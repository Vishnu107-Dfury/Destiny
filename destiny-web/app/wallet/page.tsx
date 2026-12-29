"use client";

import React, { useState } from "react";
import Link from "next/link";
import { MobileNav } from "@/components/MobileNav";

type Currency = "usd" | "jpy";

export default function SharedWalletPage() {
  const [curr, setCurr] = useState<Currency>("usd");
  const [finzoDismissed, setFinzoDismissed] = useState(false);
  const [simplifyDebts, setSimplifyDebts] = useState(true);
  const [actionAlert, setActionAlert] = useState<string | null>(null);
  const [showAddModal, setShowAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState("");
  const [newAmount, setNewAmount] = useState("");

  const triggerAlert = (msg: string) => {
    setActionAlert(msg);
    setTimeout(() => setActionAlert(null), 3000);
  };

  const isUSD = curr === "usd";

  return (
    <div className="relative min-h-screen bg-[#09090b] text-[#fafafa] flex flex-col font-sans select-none selection:bg-purple-500/30">
      {/* Top Header */}
      <header className="fixed top-0 left-0 right-0 max-w-[430px] mx-auto z-50 bg-[#0c0c0f]/80 backdrop-blur-xl pt-safe shadow-[0_1px_8px_rgba(0,0,0,0.4)] border-b border-zinc-800/60">
        <div className="h-16 px-4 flex items-center justify-between">
          <Link href="/" className="flex items-center gap-2.5">
            <img
              alt="Destiny Logo"
              className="h-8 w-auto object-contain"
              src="/brand/destiny-logo.png"
            />
            <div className="flex flex-col">
              <span className="text-xs tracking-widest uppercase font-semibold text-violet-400">Destiny</span>
              <span className="text-sm font-medium tracking-tight text-zinc-400 truncate max-w-[130px]">Wallet</span>
            </div>
          </Link>
          <div className="flex items-center gap-2">
            <button
              onClick={() => triggerAlert("All transaction receipts synced with Kyoto group ledger.")}
              aria-label="Notifications"
              className="w-11 h-11 flex items-center justify-center rounded-full text-zinc-400 hover:text-zinc-100 hover:bg-zinc-900 transition-colors"
            >
              <span className="material-symbols-outlined text-xl">notifications</span>
            </button>
            <Link
              href="/profile"
              className="relative flex items-center justify-center p-0.5 rounded-full ring-1 ring-violet-400/40"
            >
              <img
                alt="Profile"
                className="w-8 h-8 rounded-full object-cover"
                src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
              />
            </Link>
          </div>
        </div>
      </header>

      {/* Action Toast */}
      {actionAlert && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/50 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-violet-400 text-lg">check_circle</span>
            <span className="text-xs text-zinc-200 font-medium">{actionAlert}</span>
          </div>
          <button onClick={() => setActionAlert(null)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* Add Expense Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-[#121217] border border-violet-500/40 rounded-2xl max-w-sm w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between">
              <h3 className="font-bold text-white text-base flex items-center gap-2">
                <span className="material-symbols-outlined text-violet-400">add_circle</span>
                Add New Shared Expense
              </h3>
              <button onClick={() => setShowAddModal(false)} className="text-zinc-400 hover:text-white">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>
            <div className="space-y-3">
              <div>
                <label className="text-xs text-zinc-400 block mb-1">Expense Title</label>
                <input
                  type="text"
                  placeholder="e.g. Kyoto Craft Beer & Gyoza"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-3.5 py-2.5 text-xs text-white focus:outline-none focus:border-violet-400"
                />
              </div>
              <div>
                <label className="text-xs text-zinc-400 block mb-1">
                  Amount in {isUSD ? "USD ($)" : "JPY (¥)"}
                </label>
                <input
                  type="number"
                  placeholder={isUSD ? "42.00" : "6400"}
                  value={newAmount}
                  onChange={(e) => setNewAmount(e.target.value)}
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-3.5 py-2.5 text-xs text-white font-mono focus:outline-none focus:border-violet-400"
                />
              </div>
              <p className="text-[11px] text-zinc-500">Split equally across 4 travelers (Elena, Marcus, Kenji, Sophie).</p>
            </div>
            <div className="flex gap-2 pt-1">
              <button
                onClick={() => setShowAddModal(false)}
                className="flex-1 py-2.5 rounded-xl bg-zinc-800 text-zinc-300 text-xs font-semibold hover:bg-zinc-700"
              >
                Cancel
              </button>
              <button
                onClick={() => {
                  setShowAddModal(false);
                  triggerAlert(`Added "${newTitle || "Expense"}" for ${isUSD ? "$" : "¥"}${newAmount || "35"}! Split updated.`);
                  setNewTitle("");
                  setNewAmount("");
                }}
                className="flex-1 py-2.5 rounded-xl bg-violet-600 hover:bg-violet-500 text-white text-xs font-semibold shadow-lg shadow-violet-950/40"
              >
                Save Split
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Main Content */}
      <main className="flex flex-col relative w-full pt-16 pb-24 bg-[#09090b] min-h-screen">
        {/* Ambient Lights */}
        <div className="fixed inset-0 pointer-events-none overflow-hidden z-0">
          <div
            className="absolute -top-24 -left-20 w-96 h-96 rounded-full blur-3xl opacity-80 pointer-events-none"
            style={{
              background: "radial-gradient(circle, rgba(139, 92, 246, 0.18) 0%, rgba(79, 70, 229, 0.08) 50%, transparent 70%)",
            }}
          />
          <div
            className="absolute top-1/4 -right-24 w-80 h-80 rounded-full blur-3xl opacity-75 pointer-events-none"
            style={{
              background: "radial-gradient(circle, rgba(79, 70, 229, 0.14) 0%, rgba(167, 139, 250, 0.06) 60%, transparent 75%)",
            }}
          />
          <div
            className="absolute bottom-16 -left-10 w-72 h-72 rounded-full blur-3xl opacity-70 pointer-events-none"
            style={{
              background: "radial-gradient(circle, rgba(124, 58, 237, 0.15) 0%, transparent 65%)",
            }}
          />
        </div>

        <div className="flex flex-col w-full px-4 pt-2 pb-8 gap-5 relative z-10">
          {/* Header Sub-bar: Title & Currency Selector */}
          <div className="flex items-center justify-between">
            <div className="flex flex-col">
              <div className="flex items-center gap-1.5">
                <span className="w-1.5 h-1.5 rounded-full bg-violet-400 animate-pulse" />
                <span className="text-[11px] font-semibold tracking-wider uppercase text-zinc-400">Kyoto Expedition</span>
              </div>
              <h1 className="text-xl font-bold tracking-tight text-white">Shared Expenses</h1>
            </div>

            {/* Currency Toggle Pill */}
            <div className="flex items-center bg-[#18181f] p-1 rounded-full shadow-inner border border-zinc-800">
              <button
                onClick={() => setCurr("usd")}
                className={`px-3 py-1 rounded-full text-xs transition-all flex items-center gap-1 ${
                  isUSD
                    ? "font-semibold bg-violet-400 text-[#0a0012] shadow-sm"
                    : "font-medium text-zinc-400 hover:text-white"
                }`}
                type="button"
              >
                <span>USD</span>
                <span className="text-[10px] opacity-75 font-normal">($)</span>
              </button>
              <button
                onClick={() => setCurr("jpy")}
                className={`px-3 py-1 rounded-full text-xs transition-all flex items-center gap-1 ${
                  !isUSD
                    ? "font-semibold bg-violet-400 text-[#0a0012] shadow-sm"
                    : "font-medium text-zinc-400 hover:text-white"
                }`}
                type="button"
              >
                <span>JPY</span>
                <span className="text-[10px] opacity-75 font-normal">(¥)</span>
              </button>
            </div>
          </div>

          {/* Finzo Assistant Tip Card */}
          {!finzoDismissed && (
            <div
              className="relative overflow-hidden rounded-xl p-4 shadow-sm flex items-center gap-3.5 transition-all duration-300"
              style={{
                background: "rgba(18, 18, 21, 0.72)",
                backdropFilter: "blur(16px)",
                border: "1px solid rgba(167, 139, 250, 0.18)",
                boxShadow: "rgba(0, 0, 0, 0.5) 0px 4px 20px -2px",
              }}
            >
              <div className="relative shrink-0 w-16 h-16 flex items-center justify-center">
                <div className="absolute inset-0 bg-violet-500/20 rounded-full blur-md" />
                <img
                  alt="Finzo AI mascot"
                  className="relative w-16 h-16 object-contain select-none animate-finzo-float"
                  src="/brand/finzo-flamingo.png"
                />
              </div>
              <div className="flex-1 min-w-0 pr-6">
                <div className="flex items-center gap-1.5 mb-1">
                  <span className="text-[10px] uppercase font-bold tracking-wider text-violet-400 bg-violet-500/10 px-1.5 py-0.5 rounded">
                    Finzo Travel AI
                  </span>
                  <span className="text-[11px] text-emerald-400 flex items-center gap-0.5">
                    <span className="material-symbols-outlined text-[12px]">auto_awesome</span> Tip
                  </span>
                </div>
                <p className="text-xs text-white leading-snug">
                  Elena, you&apos;re owed{" "}
                  <span className="font-semibold text-emerald-400 font-mono">
                    {isUSD ? "+$142.00" : "+¥21,800"}
                  </span>{" "}
                  from 3 travel buddies. Settling now clears all transit & temple splits!
                </p>
              </div>
              <button
                onClick={() => setFinzoDismissed(true)}
                aria-label="Dismiss suggestion"
                className="absolute top-2.5 right-2.5 w-6 h-6 flex items-center justify-center rounded-full text-zinc-400 hover:text-white hover:bg-zinc-800 transition-colors"
              >
                <span className="material-symbols-outlined text-base">close</span>
              </button>
            </div>
          )}

          {/* Total Group Spend Bento Card */}
          <div
            className="relative overflow-hidden rounded-xl p-5 shadow-lg"
            style={{
              background: "linear-gradient(135deg, rgba(24, 24, 27, 0.78) 0%, rgba(18, 18, 21, 0.82) 100%)",
              backdropFilter: "blur(16px)",
              border: "1px solid rgba(167, 139, 250, 0.22)",
              boxShadow: "rgba(139, 92, 246, 0.12) 0px 8px 32px -4px",
            }}
          >
            <div className="flex items-start justify-between">
              <div className="space-y-1">
                <span className="text-xs font-medium tracking-wide uppercase text-zinc-400">Total Shared Spend</span>
                <div className="flex items-baseline gap-2">
                  <span className="text-3xl font-extrabold tracking-tight text-white font-mono">
                    {isUSD ? "$1,840.50" : "¥283,500"}
                  </span>
                  <span className="text-xs text-zinc-400">/ 14 splits</span>
                </div>
              </div>

              {/* Net Balance Highlight Badge */}
              <div className="bg-emerald-950/40 border border-emerald-500/30 px-3 py-1.5 rounded-lg flex items-center gap-1.5 text-emerald-400">
                <span className="material-symbols-outlined text-sm">trending_up</span>
                <div className="flex flex-col text-right">
                  <span className="text-[10px] font-medium leading-none text-emerald-300">You are owed</span>
                  <span className="text-xs font-bold leading-tight font-mono">
                    {isUSD ? "+$142.00" : "+¥21,800"}
                  </span>
                </div>
              </div>
            </div>

            {/* Spending Breakdown Pill Bar */}
            <div className="mt-4 pt-3.5 bg-zinc-950/70 border border-zinc-800/80 rounded-lg p-3 flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <div className="w-2 h-2 rounded-full bg-violet-400" />
                <div className="flex flex-col">
                  <span className="text-[10px] text-zinc-400 font-medium uppercase">Paid by you</span>
                  <span className="text-xs font-semibold text-white font-mono">
                    {isUSD ? "$418.00" : "¥64,500"}
                  </span>
                </div>
              </div>
              <div className="h-6 w-px bg-zinc-800" />
              <div className="flex items-center gap-2">
                <div className="w-2 h-2 rounded-full bg-zinc-500" />
                <div className="flex flex-col">
                  <span className="text-[10px] text-zinc-400 font-medium uppercase">Group share</span>
                  <span className="text-xs font-semibold text-white font-mono">
                    {isUSD ? "$1,422.50" : "¥219,000"}
                  </span>
                </div>
              </div>
              <div className="h-6 w-px bg-zinc-800" />
              <div className="flex items-center gap-2">
                <div className="w-2 h-2 rounded-full bg-emerald-400" />
                <div className="flex flex-col">
                  <span className="text-[10px] text-zinc-400 font-medium uppercase">Status</span>
                  <span className="text-xs font-semibold text-emerald-400">On Track</span>
                </div>
              </div>
            </div>
          </div>

          {/* Primary Action CTA */}
          <button
            onClick={() => setShowAddModal(true)}
            className="w-full h-12 bg-violet-400 text-[#0a0012] font-semibold text-sm rounded-xl shadow-lg flex items-center justify-center gap-2 hover:bg-violet-300 active:scale-[0.99] transition-all"
            type="button"
          >
            <span className="material-symbols-outlined text-lg">add_circle</span>
            <span>+ Add New Expense</span>
          </button>

          {/* Settlement Balances Section */}
          <div className="flex flex-col gap-3">
            <div className="flex items-center justify-between">
              <h2 className="text-xs font-bold uppercase tracking-wider text-zinc-400">Settlement Balances</h2>
              {/* Simplify Debts Toggle */}
              <label className="flex items-center gap-2 cursor-pointer select-none">
                <span className="text-xs text-zinc-400 hover:text-white transition-colors">Simplify Debts</span>
                <div className="relative">
                  <input
                    checked={simplifyDebts}
                    onChange={(e) => setSimplifyDebts(e.target.checked)}
                    className="sr-only peer"
                    type="checkbox"
                  />
                  <div className="w-8 h-4 bg-zinc-800 peer-checked:bg-violet-600 rounded-full transition-colors" />
                  <div className={`dot absolute left-0.5 top-0.5 bg-white w-3 h-3 rounded-full transition-transform ${simplifyDebts ? "translate-x-4" : ""}`} />
                </div>
              </label>
            </div>

            {/* Settlement Cards List */}
            <div className="flex flex-col gap-2">
              {/* Member 1: Marcus */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] rounded-lg border border-zinc-800/80 hover:bg-[#18181f] transition-colors">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative shrink-0">
                    <img
                      className="w-10 h-10 rounded-full object-cover bg-zinc-800"
                      alt="Marcus"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuBDdCTvMA1kuFL4hf6bKfoRxUb7T403aNn82mo7u3LTBl6Fx_U3gvLbTX4PQiCn4dq8neHbLaqri0Tk8SmsoiKiuVJBdXYqClrQJM5QFprZHYAwPnc-Ad5eF5GfWXuubgLREknQqpm2ci_AO2AV5LIvBDAKaTJkw_KApBQsOEagiUvp5AXUUcLKTZXOqMmFv4i5EuhFtU7QAHg0ugeOolr7i5eN_PMTLDh0sqhKuUY"
                    />
                    <span className="absolute bottom-0 right-0 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-semibold text-white truncate">Marcus Vance</span>
                    <span className="text-xs text-emerald-400 flex items-center gap-1 font-mono">
                      Owes you <strong>{isUSD ? "$86.00" : "¥13,200"}</strong>
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => triggerAlert("Payment request sent to Marcus Vance for " + (isUSD ? "$86.00" : "¥13,200"))}
                  className="px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-zinc-800 text-violet-300 hover:bg-violet-400 hover:text-[#0a0012] transition-colors flex items-center gap-1"
                  type="button"
                >
                  <span className="material-symbols-outlined text-sm">send</span>
                  Request
                </button>
              </div>

              {/* Member 2: Kenji */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] rounded-lg border border-zinc-800/80 hover:bg-[#18181f] transition-colors">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative shrink-0">
                    <img
                      className="w-10 h-10 rounded-full object-cover bg-zinc-800"
                      alt="Kenji"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuAeoW3o8tmuEEUkaqvKB8cNCZUVVmJRe4udgZw3HbF9nJr81f0hYf-xgkuyi6fhwVaT2eBcYkjxCjM9guy3CKDV14si4hHyvBKLcrP8hYvTLErQiiwlUSZobrPRxKXv-1OrF8lXHbfFcjWfiaxjC8Tqypo8JVVRJcYlcST7iBFIyaHoUbtKMHcbS2rOJzrXYATwPfD67JDLqrCx_7FXhfpcmaQppJrFAVaASIcUm2k"
                    />
                    <span className="absolute bottom-0 right-0 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-semibold text-white truncate">Kenji Sato</span>
                    <span className="text-xs text-emerald-400 flex items-center gap-1 font-mono">
                      Owes you <strong>{isUSD ? "$56.00" : "¥8,600"}</strong>
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => triggerAlert("Payment request sent to Kenji Sato for " + (isUSD ? "$56.00" : "¥8,600"))}
                  className="px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-zinc-800 text-violet-300 hover:bg-violet-400 hover:text-[#0a0012] transition-colors flex items-center gap-1"
                  type="button"
                >
                  <span className="material-symbols-outlined text-sm">send</span>
                  Request
                </button>
              </div>

              {/* Member 3: Sophie */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] rounded-lg border border-zinc-800/80 opacity-80 hover:opacity-100 transition-opacity">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative shrink-0">
                    <img
                      className="w-10 h-10 rounded-full object-cover bg-zinc-800"
                      alt="Sophie"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuCfXd-okjIxKoVT5OVlFVazARwLR9JVMreXOjWOq0g7rV9YKCzhn1TUEjaOfDAbLFUeVyWIj7MCBoxKUN0EguacLUADYIGnrxpRFv_kd_2XpAFuhVFg-FrUd8Id0AR-fw4j5URYNUyhMZ30UxvqyYTBdssRc2SfDZklTA0_YVi7EQn1H8ySBseNuV6CZoh9X8FP5mUzXRYUk0yx8hG5bmqghi8xs6HNSdhHllqI-vA"
                    />
                    <span className="absolute bottom-0 right-0 w-2.5 h-2.5 rounded-full bg-zinc-500" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-semibold text-white truncate">Sophie Chang</span>
                    <span className="text-xs text-zinc-400">All settled with you</span>
                  </div>
                </div>
                <span className="px-3 py-1 rounded-md text-[11px] font-medium bg-zinc-900 border border-zinc-800 text-zinc-400 flex items-center gap-1">
                  <span className="material-symbols-outlined text-xs text-emerald-400">check_circle</span>
                  Settled
                </span>
              </div>
            </div>
          </div>

          {/* Recent Expenses Ledger */}
          <div className="flex flex-col gap-3">
            <div className="flex items-center justify-between">
              <h2 className="text-xs font-bold uppercase tracking-wider text-zinc-400">Recent Expenses</h2>
              <span className="text-xs text-zinc-400">Today & Yesterday</span>
            </div>

            <div className="flex flex-col gap-2">
              {/* Item 1 */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] border border-zinc-800/80 rounded-lg hover:bg-[#18181f] transition-colors cursor-pointer group">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-lg bg-zinc-900 border border-zinc-800 flex items-center justify-center text-violet-400 shrink-0 group-hover:scale-105 transition-transform">
                    <span className="material-symbols-outlined text-xl">restaurant</span>
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-medium text-white truncate">Nishiki Market Street Lunch</span>
                    <div className="flex items-center gap-1.5 text-xs text-zinc-400">
                      <span>Paid by you</span>
                      <span className="w-1 h-1 rounded-full bg-zinc-500" />
                      <span className="text-emerald-400 font-mono">
                        You lent {isUSD ? "$73.50" : "¥11,300"}
                      </span>
                    </div>
                  </div>
                </div>
                <div className="flex flex-col items-end shrink-0 pl-2">
                  <span className="text-sm font-bold text-white font-mono">
                    {isUSD ? "$98.00" : "¥15,100"}
                  </span>
                  <span className="text-[10px] text-zinc-400">Oct 24, 1:20 PM</span>
                </div>
              </div>

              {/* Item 2 */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] border border-zinc-800/80 rounded-lg hover:bg-[#18181f] transition-colors cursor-pointer group">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-lg bg-zinc-900 border border-zinc-800 flex items-center justify-center text-violet-300 shrink-0 group-hover:scale-105 transition-transform">
                    <span className="material-symbols-outlined text-xl">temple_buddhist</span>
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-medium text-white truncate">Tenryu-ji Temple Entry</span>
                    <div className="flex items-center gap-1.5 text-xs text-zinc-400">
                      <span>Paid by Marcus</span>
                      <span className="w-1 h-1 rounded-full bg-zinc-500" />
                      <span className="text-rose-400 font-mono">
                        You owe {isUSD ? "$11.00" : "¥1,700"}
                      </span>
                    </div>
                  </div>
                </div>
                <div className="flex flex-col items-end shrink-0 pl-2">
                  <span className="text-sm font-bold text-white font-mono">
                    {isUSD ? "$44.00" : "¥6,800"}
                  </span>
                  <span className="text-[10px] text-zinc-400">Oct 24, 10:15 AM</span>
                </div>
              </div>

              {/* Item 3 */}
              <div className="flex items-center justify-between p-3.5 bg-[#121217] border border-zinc-800/80 rounded-lg hover:bg-[#18181f] transition-colors cursor-pointer group">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-lg bg-zinc-900 border border-zinc-800 flex items-center justify-center text-violet-400 shrink-0 group-hover:scale-105 transition-transform">
                    <span className="material-symbols-outlined text-xl">train</span>
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-sm font-medium text-white truncate">Sagano Romantic Train</span>
                    <div className="flex items-center gap-1.5 text-xs text-zinc-400">
                      <span>Paid by you</span>
                      <span className="w-1 h-1 rounded-full bg-zinc-500" />
                      <span className="text-emerald-400 font-mono">
                        You lent {isUSD ? "$51.00" : "¥7,850"}
                      </span>
                    </div>
                  </div>
                </div>
                <div className="flex flex-col items-end shrink-0 pl-2">
                  <span className="text-sm font-bold text-white font-mono">
                    {isUSD ? "$68.00" : "¥10,500"}
                  </span>
                  <span className="text-[10px] text-zinc-400">Oct 23, 3:45 PM</span>
                </div>
              </div>
            </div>

            {/* View All Link */}
            <button
              onClick={() => triggerAlert("Showing all 14 Kyoto expedition expenses.")}
              className="w-full py-2.5 flex items-center justify-center gap-1.5 text-xs font-semibold text-violet-400 hover:text-violet-300 transition-colors"
              type="button"
            >
              <span>See all 14 Kyoto expenses</span>
              <span className="material-symbols-outlined text-base">arrow_forward</span>
            </button>
          </div>

          {/* Footer Actions / Exports */}
          <div className="pt-2 flex flex-col gap-2">
            <div className="grid grid-cols-2 gap-2">
              <button
                onClick={() => triggerAlert("Exporting Kyoto Summary PDF report...")}
                className="h-10 bg-[#121217] border border-zinc-800 rounded-lg text-xs font-medium text-zinc-300 hover:text-white hover:bg-zinc-800 transition-colors flex items-center justify-center gap-2"
                type="button"
              >
                <span className="material-symbols-outlined text-base text-violet-400">picture_as_pdf</span>
                <span>Summary PDF</span>
              </button>
              <button
                onClick={() => triggerAlert("Exporting CSV sheet...")}
                className="h-10 bg-[#121217] border border-zinc-800 rounded-lg text-xs font-medium text-zinc-300 hover:text-white hover:bg-zinc-800 transition-colors flex items-center justify-center gap-2"
                type="button"
              >
                <span className="material-symbols-outlined text-base text-emerald-400">table_chart</span>
                <span>Export CSV</span>
              </button>
            </div>
            <div className="flex items-center justify-center gap-1.5 text-[11px] text-zinc-500 py-2">
              <span className="material-symbols-outlined text-xs text-violet-400">lock</span>
              <span>Encrypted multi-currency ledger • Auto-synced with group</span>
            </div>
          </div>
        </div>
      </main>

      {/* 5-Tab Bottom Navigation */}
      <MobileNav />
    </div>
  );
}
