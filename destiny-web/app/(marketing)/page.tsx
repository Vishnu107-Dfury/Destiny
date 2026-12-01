"use client";

import React, { useState } from "react";
import Link from "next/link";
import { MobileNav } from "@/components/MobileNav";

export default function HomeDashboardPage() {
  const [showNotificationToast, setShowNotificationToast] = useState(false);
  const [showWeatherModal, setShowWeatherModal] = useState(false);

  return (
    <div className="relative min-h-screen bg-[#09090b] text-[#fafafa] flex flex-col font-sans select-none">
      {/* Subtle ambient background violet glow */}
      <div aria-hidden="true" className="fixed inset-0 pointer-events-none z-0 overflow-hidden">
        <div className="absolute -top-[15%] -right-[10%] w-[520px] h-[480px] rounded-full bg-violet-600/15 blur-[120px] pointer-events-none" />
        <div className="absolute top-[35%] -left-[15%] w-[420px] h-[450px] rounded-full bg-indigo-600/12 blur-[130px] pointer-events-none" />
        <div className="absolute -bottom-[10%] right-[10%] w-[480px] h-[420px] rounded-full bg-purple-600/10 blur-[130px] pointer-events-none" />
        <div
          className="absolute inset-0 pointer-events-none opacity-[0.07]"
          style={{
            backgroundImage:
              "radial-gradient(rgba(167, 139, 250, 0.2) 1px, transparent 1px), radial-gradient(rgba(139, 92, 246, 0.08) 1px, transparent 1px)",
            backgroundSize: "32px 32px, 96px 96px",
            backgroundPosition: "0px 0px, 16px 16px",
          }}
        />
        <svg
          className="absolute inset-0 w-full h-full pointer-events-none"
          style={{ opacity: 0.04 }}
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <pattern height="80" id="celestial-grid" patternUnits="userSpaceOnUse" width="80">
              <path d="M 80 0 L 0 0 0 80" fill="none" stroke="#a78bfa" strokeDasharray="2 4" strokeWidth="0.6" />
              <circle cx="40" cy="40" fill="#c4b5fd" r="0.8" />
              <circle cx="0" cy="0" fill="#a78bfa" r="1.2" />
              <circle cx="80" cy="0" fill="#a78bfa" r="1.2" />
              <circle cx="0" cy="80" fill="#a78bfa" r="1.2" />
              <circle cx="80" cy="80" fill="#a78bfa" r="1.2" />
            </pattern>
          </defs>
          <rect fill="url(#celestial-grid)" height="100%" width="100%" />
        </svg>
      </div>

      {/* Header (pinned to mobile viewport) */}
      <header className="fixed top-0 left-0 right-0 max-w-[430px] mx-auto z-50 bg-[#09090b]/85 backdrop-blur-xl pt-safe border-b border-zinc-800/60 shadow-[0_4px_24px_rgba(0,0,0,0.5)]">
        <div className="h-16 px-4 flex items-center justify-between">
          {/* Logo & Trip info */}
          <div className="flex items-center gap-2.5">
            <div className="relative">
              <img
                alt="Destiny Compass"
                className="w-9 h-9 rounded-xl object-cover ring-1 ring-violet-500/30 shadow-md bg-zinc-950"
                src="/stitch/destiny_logo.png"
              />
              <span className="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 bg-emerald-400 rounded-full ring-2 ring-[#09090b]" />
            </div>
            <div className="flex flex-col">
              <span className="text-sm font-bold text-white tracking-tight flex items-center gap-1.5">
                Finzo <span className="text-zinc-500 font-normal">•</span> <span className="text-violet-300 font-medium text-xs">Kyoto Tour</span>
              </span>
              <span className="text-[11px] text-zinc-400">Day 3 of 7 Active</span>
            </div>
          </div>

          {/* Right Actions: Weather Icon beside Profile & Notifications */}
          <div className="flex items-center gap-2">
            {/* Weather icon/badge in navbar */}
            <button
              onClick={() => setShowWeatherModal(true)}
              aria-label="Current Weather"
              className="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-zinc-900/90 hover:bg-zinc-800 border border-zinc-800/90 text-zinc-200 shadow-inner transition-colors"
            >
              <span className="material-symbols-outlined text-[15px] text-amber-300">sunny</span>
              <span className="text-[11px] font-semibold tracking-tight text-white">21°C</span>
              <span className="text-[10px] text-zinc-400">Clear</span>
            </button>

            {/* Notifications */}
            <button
              onClick={() => {
                setShowNotificationToast(true);
                setTimeout(() => setShowNotificationToast(false), 3000);
              }}
              aria-label="Notifications"
              className="w-9 h-9 flex items-center justify-center rounded-full text-zinc-300 hover:text-white bg-zinc-900/80 border border-zinc-800/80 hover:border-violet-500/40 transition-colors relative"
            >
              <span className="material-symbols-outlined text-[19px]">notifications</span>
              <span className="absolute top-1.5 right-1.5 w-1.5 h-1.5 bg-violet-400 rounded-full ring-2 ring-[#09090b]" />
            </button>

            {/* Profile Avatar */}
            <Link
              href="/profile"
              aria-label="Account Settings"
              className="w-9 h-9 flex items-center justify-center rounded-full ring-2 ring-violet-500/40 p-0.5 transition-transform active:scale-95"
            >
              <img
                alt="Elena Profile"
                className="w-8 h-8 rounded-full object-cover"
                src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
              />
            </Link>
          </div>
        </div>
      </header>

      {/* Weather Forecast Modal */}
      {showWeatherModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-[#121217] border border-violet-500/40 rounded-2xl max-w-sm w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="material-symbols-outlined text-amber-300 text-2xl">wb_sunny</span>
                <div>
                  <h3 className="font-bold text-white text-base">Kyoto Weather Radar</h3>
                  <span className="text-[11px] text-zinc-400">Arashiyama & Kansai Region</span>
                </div>
              </div>
              <button onClick={() => setShowWeatherModal(false)} className="text-zinc-400 hover:text-white">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>

            <div className="p-4 bg-zinc-950 rounded-xl border border-zinc-800 space-y-3">
              <div className="flex items-center justify-between">
                <div>
                  <span className="text-3xl font-extrabold text-white">21°C</span>
                  <span className="block text-xs text-emerald-400 font-medium">Clear Skies • High Vis</span>
                </div>
                <div className="text-right text-[11px] text-zinc-400 space-y-0.5">
                  <div>Humidity: <strong className="text-white">45%</strong></div>
                  <div>Wind: <strong className="text-white">6 km/h</strong></div>
                  <div>UV Index: <strong className="text-white">3 (Moderate)</strong></div>
                </div>
              </div>

              {/* 3-day micro forecast */}
              <div className="grid grid-cols-3 gap-2 pt-2 border-t border-zinc-800 text-center text-xs">
                <div className="p-2 rounded-lg bg-zinc-900">
                  <span className="text-[10px] text-zinc-400 block">Today</span>
                  <span className="text-lg">☀️</span>
                  <span className="block font-semibold text-white">21°C</span>
                </div>
                <div className="p-2 rounded-lg bg-zinc-900">
                  <span className="text-[10px] text-zinc-400 block">Thu</span>
                  <span className="text-lg">🌧️</span>
                  <span className="block font-semibold text-cyan-300">17°C</span>
                </div>
                <div className="p-2 rounded-lg bg-zinc-900">
                  <span className="text-[10px] text-zinc-400 block">Fri</span>
                  <span className="text-lg">⛅</span>
                  <span className="block font-semibold text-white">19°C</span>
                </div>
              </div>
            </div>

            <button
              onClick={() => setShowWeatherModal(false)}
              className="w-full py-2.5 rounded-xl bg-violet-600 hover:bg-violet-500 text-white font-semibold text-xs transition"
            >
              Close
            </button>
          </div>
        </div>
      )}

      {/* Notification Toast */}
      {showNotificationToast && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/40 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2.5">
            <span className="material-symbols-outlined text-violet-400 text-lg">check_circle</span>
            <span className="text-xs text-zinc-200">All 4 companions connected via RTK beacon.</span>
          </div>
          <button onClick={() => setShowNotificationToast(false)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* Main Content */}
      <main className="flex-1 flex flex-col relative z-10 w-full px-4 pt-20 pb-28 gap-5">
        {/* Greeting & Status */}
        <div className="flex items-center justify-between pt-1">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
              Good morning, Elena <span className="inline-block text-xl">👋</span>
            </h1>
            <p className="text-xs font-medium text-zinc-400 mt-0.5">Kyoto, Kansai Region • Autumn Expedition</p>
          </div>
          <div className="inline-flex items-center gap-1.5 bg-violet-500/10 border border-violet-500/30 px-3 py-1.5 rounded-full shadow-[0_0_12px_rgba(167,139,250,0.15)]">
            <span className="w-1.5 h-1.5 rounded-full bg-violet-400 animate-pulse" />
            <span className="text-[11px] font-semibold text-violet-300 uppercase tracking-wider">Live Sync</span>
          </div>
        </div>

        {/* Active Trip Hero Card */}
        <div
          className="relative overflow-hidden rounded-2xl bg-[#121217] border border-zinc-800/90 shadow-xl p-5 flex flex-col gap-4"
          style={{
            background: "rgba(18, 18, 23, 0.75)",
            backdropFilter: "blur(16px)",
            border: "1px solid rgba(167, 139, 250, 0.15)",
          }}
        >
          {/* Glow ambient in card */}
          <div className="absolute -top-12 -right-12 w-44 h-44 bg-violet-600/10 rounded-full blur-2xl pointer-events-none" />

          {/* Top Badges */}
          <div className="relative z-10 flex items-center justify-between">
            <div className="inline-flex items-center gap-2 bg-violet-500/15 border border-violet-400/30 px-3 py-1 rounded-full">
              <span className="w-2 h-2 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
              <span className="text-xs font-semibold text-violet-200">Active Now</span>
              <span className="text-violet-400/60">•</span>
              <span className="text-xs text-violet-300 font-medium">Day 3 of 7</span>
            </div>
            <div className="inline-flex items-center gap-1.5 bg-zinc-900/90 border border-zinc-800 px-2.5 py-1 rounded-full text-zinc-300 text-xs">
              <span className="material-symbols-outlined text-[15px] text-violet-400">calendar_today</span>
              <span className="font-medium">Oct 14–21</span>
            </div>
          </div>

          {/* Title & Next Destination */}
          <div className="relative z-10 flex flex-col gap-1.5">
            <h2 className="text-xl font-bold text-white tracking-tight">Kyoto Autumn Expedition</h2>
            <div className="flex items-center gap-2 text-zinc-300 text-xs">
              <span className="material-symbols-outlined text-[16px] text-violet-400">near_me</span>
              <span className="truncate">
                Next: <strong className="text-zinc-100 font-medium">Tenryu-ji Temple Zen Gardens</strong> in 45m
              </span>
            </div>
          </div>

          {/* Companion Avatars */}
          <div className="relative z-10 flex items-center justify-between pt-1">
            <div className="flex items-center gap-2.5">
              <div className="flex -space-x-2 overflow-hidden py-0.5">
                <img
                  className="inline-block h-8 w-8 rounded-full object-cover ring-2 ring-[#121217]"
                  alt="Elena profile"
                  src="https://lh3.googleusercontent.com/aida-public/AB6AXuAOM_pcKAV-fkZ0RXX3r5kfpdszsRQS8vQYXf7ACG8_AmZDojhWSbQbL_vF0fDoBl_IwRCFLQTO7AaSGCcVKrddljv0rKAD7bPAeEN2OK1PSVtWClIcGzHq-EnGK7DQABmUx-tVdOnyWXBRungihvSbb30cgH-8YUPpNkOXV4PrmFQ5qGTcSFLYbPsdQq9Yd9DPSUiudyOK2vkBdNs3nFazjAXASxBa_56OTMNrFLA"
                />
                <img
                  className="inline-block h-8 w-8 rounded-full object-cover ring-2 ring-[#121217]"
                  alt="Marcus profile"
                  src="https://lh3.googleusercontent.com/aida-public/AB6AXuDJk_BLWjlQqAQkUWoAPlPBN4OM52tblAQFLdFciNtqvf3Mq6L1-6lgDM_WCE_Lq_MC2yEk2dGaPXox2uxHuiexUTnbVfpxy20iVUmjI8IphI7l6bhlFCrE10m5c2rq-MatQJcQqgnrGwv2f0KWYvdU_K394RXnxQDxxhEUJ9f8PY5HFLk4PZ6v-b6er114Ea9f6iZJQS7QelumLqq899-JeIPQ-8_i_5i155Vdjqk"
                />
                <img
                  className="inline-block h-8 w-8 rounded-full object-cover ring-2 ring-[#121217]"
                  alt="Chloe profile"
                  src="https://lh3.googleusercontent.com/aida-public/AB6AXuAUurJe4qzexQ3o2dke14sdFr22ckHUzezG5hDA1Tj1ahwWjqNDfhkTAjo8OctndGXg7WBYGKr_4hwUQsa37c8k5z8tlonmrZoXV75F3jvJ8ZKm-YndPh-blinSzey8Dg4N1UQc1DbxYO1_PWuiih2xZD7V8SMjoD2mu33lZxFICtQyI_EA9zxb-B1J2xhXStGj-gm8MqH56HXWJ4FHo38J5ETG_5kqawcdtyQ_dug"
                />
                <div className="inline-flex h-8 w-8 items-center justify-center rounded-full bg-violet-900/80 border border-violet-500/40 text-violet-200 text-[11px] font-semibold ring-2 ring-[#121217]">
                  +1
                </div>
              </div>
              <span className="text-xs text-zinc-300 font-medium">Elena + 3 friends</span>
            </div>
          </div>

          {/* CTA Button */}
          <Link
            href="/trips"
            className="relative z-10 w-full h-11 rounded-xl bg-gradient-to-r from-violet-600 via-violet-500 to-indigo-500 text-white font-semibold text-sm shadow-[0_6px_20px_rgba(139,92,246,0.35)] hover:brightness-110 active:scale-[0.99] transition-all flex items-center justify-center gap-2 border border-violet-300/30"
          >
            <span>Open Trip Hub</span>
            <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
          </Link>
        </div>

        {/* Shared Expenses Summary Card */}
        <div
          className="rounded-2xl bg-[#121217] border border-zinc-800/90 shadow-xl p-5 flex flex-col gap-4"
          style={{
            background: "rgba(18, 18, 23, 0.75)",
            backdropFilter: "blur(16px)",
            border: "1px solid rgba(167, 139, 250, 0.15)",
          }}
        >
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="w-8 h-8 rounded-xl bg-zinc-900 border border-zinc-800 flex items-center justify-center text-violet-400">
                <span className="material-symbols-outlined text-[19px]">account_balance_wallet</span>
              </div>
              <span className="text-sm font-bold text-white tracking-tight">Shared Expenses</span>
            </div>
            <Link
              className="text-xs font-semibold text-violet-400 hover:text-violet-300 flex items-center gap-0.5 transition-colors"
              href="/wallet"
            >
              <span>Wallet</span>
              <span className="material-symbols-outlined text-[16px]">chevron_right</span>
            </Link>
          </div>

          {/* Stat Box */}
          <div className="flex items-center justify-between bg-zinc-950/80 rounded-xl p-3.5 border border-zinc-800/80 shadow-inner">
            <div className="flex flex-col">
              <span className="text-[11px] font-medium text-zinc-400">Group total spent</span>
              <span className="text-2xl font-bold text-white tracking-tight">$1,840.50</span>
            </div>
            <div className="inline-flex items-center gap-1.5 bg-emerald-500/10 border border-emerald-500/30 px-3 py-1.5 rounded-full">
              <span className="material-symbols-outlined text-emerald-400 text-[14px]">arrow_downward</span>
              <span className="text-xs font-semibold text-emerald-400">You are owed +$142.00</span>
            </div>
          </div>

          {/* Recent Transactions */}
          <div className="flex flex-col gap-2.5 pt-1">
            <div className="flex items-center justify-between p-2.5 rounded-xl bg-zinc-900/50 border border-zinc-800/60">
              <div className="flex items-center gap-3 min-w-0">
                <div className="w-9 h-9 rounded-lg bg-zinc-800/80 border border-zinc-700/60 flex items-center justify-center text-violet-300 flex-shrink-0">
                  <span className="material-symbols-outlined text-[19px]">ramen_dining</span>
                </div>
                <div className="flex flex-col min-w-0">
                  <span className="text-xs font-semibold text-zinc-100 truncate">Nishiki Market Lunch</span>
                  <span className="text-[11px] text-zinc-400 truncate">Split 4 ways • Elena paid</span>
                </div>
              </div>
              <div className="text-right flex-shrink-0 pl-2">
                <span className="text-xs font-bold text-zinc-100">-$24.50</span>
                <span className="block text-[10px] text-violet-400 font-medium">Your share</span>
              </div>
            </div>

            <div className="flex items-center justify-between p-2.5 rounded-xl bg-zinc-900/50 border border-zinc-800/60">
              <div className="flex items-center gap-3 min-w-0">
                <div className="w-9 h-9 rounded-lg bg-zinc-800/80 border border-zinc-700/60 flex items-center justify-center text-indigo-300 flex-shrink-0">
                  <span className="material-symbols-outlined text-[19px]">train</span>
                </div>
                <div className="flex flex-col min-w-0">
                  <span className="text-xs font-semibold text-zinc-100 truncate">Shinkansen Tickets</span>
                  <span className="text-[11px] text-zinc-400 truncate">Paid by Marcus • Settled</span>
                </div>
              </div>
              <div className="text-right flex-shrink-0 pl-2">
                <span className="text-xs font-bold text-emerald-400">+$68.00</span>
                <span className="block text-[10px] text-zinc-500">Reimbursed</span>
              </div>
            </div>
          </div>
        </div>

        {/* Quick Shortcuts */}
        <div className="flex flex-col gap-2.5">
          <div className="flex items-center justify-between px-1">
            <span className="text-[11px] font-bold uppercase tracking-wider text-zinc-400">Quick Shortcuts</span>
            <span className="text-[11px] text-zinc-500">Instant Actions</span>
          </div>
          <div className="flex items-center gap-3 overflow-x-auto pb-1 no-scrollbar">
            <Link
              href="/wallet"
              className="flex-shrink-0 h-10 px-4 rounded-xl bg-[#121217] hover:bg-zinc-800/80 text-zinc-200 hover:text-white font-medium text-xs flex items-center gap-2 border border-zinc-800 hover:border-violet-500/50 shadow-md transition-all active:scale-95"
            >
              <span className="material-symbols-outlined text-[18px] text-violet-400">add_circle</span>
              <span>Add Expense</span>
            </Link>
            <button
              onClick={() => setShowWeatherModal(true)}
              className="flex-shrink-0 h-10 px-4 rounded-xl bg-[#121217] hover:bg-zinc-800/80 text-zinc-200 hover:text-white font-medium text-xs flex items-center gap-2 border border-zinc-800 hover:border-violet-500/50 shadow-md transition-all active:scale-95"
            >
              <span className="material-symbols-outlined text-[18px] text-violet-400">wb_sunny</span>
              <span>Weather &amp; Radar</span>
            </button>
            <Link
              href="/navigation"
              className="flex-shrink-0 h-10 px-4 rounded-xl bg-[#121217] hover:bg-zinc-800/80 text-zinc-200 hover:text-white font-medium text-xs flex items-center gap-2 border border-zinc-800 hover:border-violet-500/50 shadow-md transition-all active:scale-95"
            >
              <span className="material-symbols-outlined text-[18px] text-violet-400">pin_drop</span>
              <span>Live Map</span>
            </Link>
          </div>
        </div>
      </main>

      {/* 5-Tab Bottom Navigation */}
      <MobileNav />
    </div>
  );
}
