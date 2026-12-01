"use client";

import React, { useState } from "react";
import Link from "next/link";
import { MobileNav } from "@/components/MobileNav";

export default function TripHubPage() {
  const [tipDismissed, setTipDismissed] = useState(false);
  const [beaconAlert, setBeaconAlert] = useState<string | null>(null);
  const [showTicketsModal, setShowTicketsModal] = useState(false);

  const triggerBeacon = () => {
    setBeaconAlert("Pinging all 4 companions... Beacons aligned within ±0.4m!");
    setTimeout(() => setBeaconAlert(null), 3500);
  };

  return (
    <div className="relative min-h-screen bg-[#09090b] text-[#fafafa] flex flex-col font-sans select-none selection:bg-purple-500/30 selection:text-purple-200">
      {/* Top App Header (Pinned to mobile width) */}
      <header className="fixed top-0 left-0 right-0 max-w-[430px] mx-auto z-50 bg-[#09090b]/90 backdrop-blur-xl pt-safe border-b border-white/[0.06] shadow-[0_4px_24px_rgba(0,0,0,0.8)]">
        <div className="h-16 px-4 flex items-center justify-between">
          {/* Finzo Mascot Logo & Title */}
          <Link href="/" className="flex items-center gap-3">
            <img
              alt="Finzo the Smiling Astronaut Shark"
              className="w-8 h-8 rounded-xl object-cover ring-1 ring-violet-500/30 shadow-[0_0_12px_rgba(167,139,250,0.35)] shrink-0 animate-finzo-float"
              src="/stitch/finzo_3d.png"
            />
            <div className="flex flex-col">
              <div className="flex items-center gap-1.5">
                <span className="text-[15px] font-bold text-white tracking-tight leading-none">Finzo Kyoto Hub</span>
              </div>
              <div className="flex items-center gap-1.5 mt-1">
                <span className="inline-block w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                <span className="text-[11px] font-medium text-zinc-400 leading-none">Live Group Sync</span>
              </div>
            </div>
          </Link>

          {/* Weather Badge & Actions */}
          <div className="flex items-center gap-2">
            <div className="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-[#18181f] border border-white/[0.08] text-zinc-200 shadow-inner">
              <span className="material-symbols-outlined text-[15px] text-amber-300">sunny</span>
              <span className="text-[11px] font-semibold tracking-tight text-white">21°C</span>
              <span className="text-[10px] text-zinc-400">Clear</span>
            </div>
            <button
              onClick={triggerBeacon}
              aria-label="Notifications"
              className="w-8 h-8 flex items-center justify-center rounded-full text-zinc-300 hover:text-white bg-[#141419] border border-white/[0.06] transition-colors relative"
            >
              <span className="material-symbols-outlined text-[18px]">notifications</span>
              <span className="absolute top-1.5 right-1.5 w-1.5 h-1.5 rounded-full bg-violet-400 ring-2 ring-[#09090b]" />
            </button>
            <Link
              href="/profile"
              aria-label="Account Settings"
              className="w-8 h-8 rounded-full overflow-hidden ring-1 ring-violet-400/40 shrink-0"
            >
              <img
                alt="Elena Profile"
                className="w-full h-full object-cover"
                src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
              />
            </Link>
          </div>
        </div>
      </header>

      {/* Beacon Toast Banner */}
      {beaconAlert && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/50 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-violet-400 text-lg animate-pulse">radar</span>
            <span className="text-xs text-zinc-200 font-medium">{beaconAlert}</span>
          </div>
          <button onClick={() => setBeaconAlert(null)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* Tickets Modal */}
      {showTicketsModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-[#121217] border border-violet-500/40 rounded-2xl max-w-sm w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="material-symbols-outlined text-violet-400">confirmation_number</span>
                <h3 className="font-bold text-white text-base">4x Tenryu-ji e-Tickets</h3>
              </div>
              <button onClick={() => setShowTicketsModal(false)} className="text-zinc-400 hover:text-white">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>
            <div className="p-4 bg-zinc-950 rounded-xl border border-zinc-800 text-center space-y-2">
              <span className="text-xs text-zinc-400 uppercase tracking-widest font-mono">PASSCODE: KYO-7842-ZEN</span>
              <div className="h-28 bg-white/10 rounded-lg flex items-center justify-center border border-dashed border-violet-400/50">
                <span className="text-xs font-mono text-violet-200">║▌║█║▌│║▌║▌█║ QR GATE PASS</span>
              </div>
              <p className="text-[11px] text-emerald-400 font-medium">Valid for Elena, Marcus, Kenji & Sophie</p>
            </div>
            <button
              onClick={() => setShowTicketsModal(false)}
              className="w-full py-2.5 rounded-xl bg-violet-600 hover:bg-violet-500 text-white font-semibold text-xs transition"
            >
              Done
            </button>
          </div>
        </div>
      )}

      {/* Main Scrollable Content */}
      <main className="flex-1 flex flex-col relative w-full px-4 pt-20 pb-32">
        {/* Ambient subtle obsidian background glow lights */}
        <div className="fixed inset-0 pointer-events-none overflow-hidden z-0">
          <div className="absolute -top-16 -left-16 w-80 h-80 rounded-full bg-violet-600/10 blur-[100px]" />
          <div className="absolute top-72 -right-20 w-80 h-80 rounded-full bg-purple-500/10 blur-[110px]" />
          <div className="absolute bottom-28 left-10 w-72 h-72 rounded-full bg-emerald-500/5 blur-[90px]" />
        </div>

        <div className="relative z-10 flex flex-col gap-4">
          {/* Expedition Title & Stage Info */}
          <section className="flex flex-col gap-1.5 pt-1">
            <div className="flex items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-violet-500/15 border border-violet-500/30 text-violet-300 text-[11px] font-semibold tracking-wider uppercase">
                <span className="w-1.5 h-1.5 rounded-full bg-violet-400 animate-pulse" />
                Day 3 of 7
              </span>
              <span className="text-[12px] font-medium text-zinc-400">Wednesday, Oct 16</span>
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-white mt-0.5">Kyoto Autumn Expedition</h1>
          </section>

          {/* 2. Finzo Travel Assistant Tip (Spacious Obsidian Card with Soft Violet Glow) */}
          {!tipDismissed && (
            <section>
              <div className="relative rounded-2xl bg-gradient-to-br from-[#15151c] to-[#101015] border border-violet-500/30 p-4 shadow-[0_8px_24px_rgba(0,0,0,0.6)] shadow-violet-950/20 backdrop-blur-md">
                <div className="flex items-start gap-3">
                  <div className="relative shrink-0 w-11 h-11 rounded-2xl overflow-hidden ring-1 ring-violet-400/40 shadow-[0_0_12px_rgba(167,139,250,0.3)] bg-[#09090b]">
                    <img
                      alt="Finzo the Smiling Astronaut Shark"
                      className="w-full h-full object-cover animate-finzo-float"
                      src="/stitch/finzo_3d.png"
                    />
                  </div>
                  <div className="flex-1 min-w-0 pr-1">
                    <div className="flex items-center gap-1.5 mb-1">
                      <span className="text-[11px] font-bold tracking-wider uppercase text-violet-300">Finzo Assistant</span>
                      <span className="text-zinc-600">•</span>
                      <span className="text-[11px] text-zinc-400">Smart Alert</span>
                    </div>
                    <p className="text-[13px] leading-relaxed text-zinc-200 mb-2">
                      <strong className="font-semibold text-white">Finzo Tip:</strong> Crowds at Tenryu-ji peak at 11:30 AM. You are{" "}
                      <span className="text-emerald-400 font-semibold">12 mins ahead of schedule</span>!
                    </p>
                    <div className="inline-flex items-center gap-2 px-2.5 py-1 rounded-full bg-violet-500/15 border border-violet-500/30 shadow-[0_0_8px_rgba(167,139,250,0.3)] text-[11px] text-violet-200">
                      <span className="material-symbols-outlined text-[13px] text-amber-300">sunny</span>
                      <span className="font-semibold text-white">21°C Clear</span>
                      <span className="text-violet-400">•</span>
                      <span className="text-violet-300 flex items-center gap-1">
                        <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                        Solar Visor Active
                      </span>
                    </div>
                  </div>
                  <button
                    onClick={() => setTipDismissed(true)}
                    aria-label="Dismiss tip"
                    className="text-zinc-500 hover:text-zinc-300 p-1 shrink-0 transition-colors"
                  >
                    <span className="material-symbols-outlined text-[16px]">close</span>
                  </button>
                </div>
              </div>
            </section>
          )}

          {/* 3. Active En Route Hero Card */}
          <section>
            <div className="relative overflow-hidden rounded-2xl bg-[#121217] border border-violet-500/20 p-5 shadow-[0_12px_36px_rgba(0,0,0,0.7)]">
              {/* Ambient card highlights */}
              <div className="absolute -top-16 -right-16 w-44 h-44 bg-violet-600/10 rounded-full blur-3xl pointer-events-none" />

              {/* Status bar row */}
              <div className="flex items-center justify-between mb-4">
                <div className="inline-flex items-center gap-2 px-2.5 py-1 rounded-full bg-violet-500/15 border border-violet-500/35 text-violet-300">
                  <span className="relative flex h-2 w-2">
                    <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-violet-400 opacity-75" />
                    <span className="relative inline-flex rounded-full h-2 w-2 bg-violet-400" />
                  </span>
                  <span className="text-[11px] font-bold tracking-wide uppercase">Now • En Route</span>
                </div>
                <div className="flex items-center gap-1.5 text-zinc-300 bg-white/[0.04] px-2.5 py-1 rounded-full border border-white/[0.06]">
                  <span className="material-symbols-outlined text-[15px] text-violet-400">schedule</span>
                  <span className="text-[12px] font-bold text-white">ETA 14 mins</span>
                  <span className="text-zinc-500 text-[11px]">• 1.2 km</span>
                </div>
              </div>

              {/* Destination Title & Thumbnail Image */}
              <div className="flex items-start justify-between gap-3 mb-5">
                <div className="flex-1 min-w-0">
                  <span className="text-[11px] font-bold text-violet-400 tracking-wider uppercase">Next Activity</span>
                  <h2 className="text-[18px] font-bold text-white tracking-tight leading-snug mt-1">Tenryu-ji Temple Zen Gardens</h2>
                  <div className="flex items-center gap-1.5 text-zinc-400 text-[12px] mt-1.5">
                    <span className="material-symbols-outlined text-[15px] text-violet-400 shrink-0">location_on</span>
                    <span className="truncate">Saga-Tenryuji, Ukyo Ward, Kyoto</span>
                  </div>
                </div>
                <div className="w-16 h-16 rounded-xl overflow-hidden shrink-0 border border-violet-500/30 shadow-md">
                  <img
                    alt="Tenryu-ji Temple Zen Garden"
                    className="w-full h-full object-cover"
                    src="https://lh3.googleusercontent.com/aida-public/AB6AXuAT7BAwTaVV6lvNEkjrhTAGiHeQTo9shXOrX3Kizqn4xgtBBORr6eIh8tT_yidZdY_cCU4x7upULDMXe90biLcJWTMsv8FZ5MvSLodlFlxQQgSQVGsvfIqIxVdbkIbAXlPpqQndB7Fc1Ocu7_cbd0c2Yd3olJHNrFeSC-zhimLxNXZiW3BZv8myIxPFfaf3364WR_Ciqsj0Z-zjQKywf1oDRsDKd_YuqVo76qj14dc"
                  />
                </div>
              </div>

              {/* Transit Route Progress Indicator */}
              <div className="rounded-xl bg-[#09090c] border border-white/[0.08] p-3.5 mb-4">
                <div className="flex items-center justify-between text-[11px] font-medium mb-2.5">
                  <span className="text-zinc-400 flex items-center gap-1">
                    <span className="material-symbols-outlined text-[13px] text-emerald-400">check_circle</span>
                    Bamboo Grove
                  </span>
                  <span className="text-violet-300 font-semibold flex items-center gap-1.5 px-2 py-0.5 rounded-full bg-violet-500/20 border border-violet-500/40 shadow-[0_0_8px_rgba(167,139,250,0.3)]">
                    <span className="w-1.5 h-1.5 rounded-full bg-violet-400 animate-pulse" />
                    Tenryu-ji (Now)
                  </span>
                  <span className="text-zinc-500">Sagano Rail</span>
                </div>
                {/* Progress Track */}
                <div className="relative w-full h-2 bg-[#1b1b22] rounded-full overflow-hidden flex items-center">
                  <div
                    className="h-full bg-gradient-to-r from-violet-600 via-violet-400 to-fuchsia-400 rounded-full shadow-[0_0_12px_rgba(167,139,250,0.8)]"
                    style={{ width: "65%" }}
                  />
                </div>
                {/* Times row */}
                <div className="flex items-center justify-between text-[11px] text-zinc-400 mt-2">
                  <span>Departed 10:45 AM</span>
                  <span className="text-violet-300 font-semibold tracking-tight">Arriving 11:00 AM</span>
                  <span className="text-zinc-500">12:40 PM</span>
                </div>
              </div>

              {/* Friends Live Sync Pill & Live Beacon Indicator */}
              <div className="flex items-center justify-between mb-4 pt-1">
                <div className="flex items-center gap-2.5">
                  <div className="flex -space-x-2 overflow-hidden">
                    <img
                      alt="Elena"
                      className="inline-block h-7 w-7 rounded-full object-cover ring-2 ring-[#121217]"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuBohto0xYuMh5ml9_Dxdko8jFb7EKxLR71jllPEbB0XIpuK3tL_PaCs3oqVbgaeWl_q6JGARLs1U9ZCsrIs3RmzWnC5EVAkvwlc4xKi4W9BpAn7ypflZ_vtAISpZ6vb-dnP8HMQlNClZL70lHrJKrNWKtSIZEaj3xgdSCBwliPsBgv1y8L6S97zDAVWqV19Z3-_n--dvM2lBE3od4J1wCgcyewpT3cl69uwPQzHrqs"
                    />
                    <img
                      alt="Marcus"
                      className="inline-block h-7 w-7 rounded-full object-cover ring-2 ring-[#121217]"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuA_1J8Q42c9fyRgrzF3O5vWyBXoBd6rVWbCH-KXnspkjtEEndi8p9zyGYCR4KpdmlNppFfj42ydvLXP9QjDIHCPNZiHXs-FQgMydO4ttodkJ94fKpz0-oH5oNEIPTwj-8VEjRjfn_lWNQdSZ2cIQZnOffiFBxy0Sp5kUDGcvenPOo4T7yw12t8saPPFxZQEmAX3gbO0g_Z5MvyaziHy4Abry_UvdWywTsrQM65H_ww"
                    />
                    <img
                      alt="Kenji"
                      className="inline-block h-7 w-7 rounded-full object-cover ring-2 ring-[#121217]"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuDFEKDWmwQdJi9BVNAJOLapgK-HZrL9CbZslO2fi0_3SAGF-NDoLaUVqv4ARbIRbaI_lh6uBjAqIwm7z5t5O0sgYeuOANA-FxvDkwFt6Ht8see0m77lU5y0it7umTKolp8kTf3FkU8NW7LOfzor6CDISwH4byAR6c_1Lm7SmUJHP0DjD5oFGXrBf0LsgA0c5idAwrLF1fWV01peEofYelJf6nvMlvtepyOb708qQKk"
                    />
                    <div className="flex h-7 w-7 items-center justify-center rounded-full bg-[#1e1e28] text-violet-300 text-[10px] font-bold ring-2 ring-[#121217] border border-violet-500/30">
                      +1
                    </div>
                  </div>
                  <span className="text-[12px] font-medium text-zinc-300">4 friends live synced</span>
                </div>
                <span className="inline-flex items-center gap-1.5 text-[11px] font-bold text-violet-300 bg-violet-500/15 border border-violet-500/30 px-2.5 py-1 rounded-full">
                  <span className="material-symbols-outlined text-[13px] text-violet-400">wifi_tethering</span>
                  GPS Live
                </span>
              </div>

              {/* Hero Action CTA */}
              <Link
                href="/navigation"
                className="w-full h-12 rounded-xl bg-gradient-to-r from-violet-600 to-indigo-600 hover:from-violet-500 hover:to-indigo-500 active:scale-[0.99] text-white font-semibold text-[14px] flex items-center justify-center gap-2 shadow-[0_4px_20px_rgba(139,92,246,0.35)] transition-all border border-violet-400/30"
              >
                <span className="material-symbols-outlined text-[19px]">map</span>
                <span>View Live Route Map</span>
                <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
              </Link>
            </div>
          </section>

          {/* 4. Quick Action Shortcuts (Spacious Pill Buttons) */}
          <section className="flex items-center gap-2 overflow-x-auto pb-1 no-scrollbar pt-1">
            <button
              onClick={() => {
                setBeaconAlert("Added optional stop: Sagano Scenic Railway ticket stop!");
                setTimeout(() => setBeaconAlert(null), 3000);
              }}
              className="flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#121217] hover:bg-[#181822] border border-violet-500/25 text-zinc-200 text-[13px] font-medium shadow-sm active:scale-95 transition-all shrink-0"
            >
              <span className="material-symbols-outlined text-[17px] text-violet-400">add_location_alt</span>
              <span>Add Stop</span>
            </button>
            <Link
              href="/wallet"
              className="flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#121217] hover:bg-[#181822] border border-violet-500/25 text-zinc-200 text-[13px] font-medium shadow-sm active:scale-95 transition-all shrink-0"
            >
              <span className="material-symbols-outlined text-[17px] text-violet-400">payments</span>
              <span>Split Transit Fare</span>
            </Link>
            <button
              onClick={triggerBeacon}
              className="flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#121217] hover:bg-[#181822] border border-violet-500/25 text-zinc-200 text-[13px] font-medium shadow-sm active:scale-95 transition-all shrink-0"
            >
              <span className="material-symbols-outlined text-[17px] text-violet-400">sensors</span>
              <span>Group Beacon</span>
            </button>
          </section>

          {/* 5. Today's Schedule Timeline */}
          <section className="flex flex-col gap-3 pt-2">
            <div className="flex items-center justify-between">
              <h3 className="text-[12px] font-bold text-zinc-400 uppercase tracking-wider">Today&apos;s Schedule</h3>
              <span className="text-[11px] font-semibold text-violet-400 flex items-center gap-1.5">
                <span className="w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_6px_#a78bfa]" />
                Timeline Synced
              </span>
            </div>

            {/* Stop 1: Done */}
            <div className="p-4 rounded-2xl bg-[#121217]/70 border border-white/[0.06] flex items-center justify-between gap-3 opacity-80">
              <div className="flex items-center gap-3 min-w-0">
                <div className="w-10 h-10 rounded-xl bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center justify-center shrink-0">
                  <span className="material-symbols-outlined text-[20px]">check_circle</span>
                </div>
                <div className="flex flex-col min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-[12px] text-zinc-400 font-medium">09:30 AM</span>
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-emerald-500/15 border border-emerald-500/30 text-emerald-400 uppercase tracking-wide">
                      Done
                    </span>
                  </div>
                  <p className="text-[14px] font-semibold text-zinc-200 truncate leading-snug">Arashiyama Bamboo Grove</p>
                  <span className="text-[12px] text-zinc-500 truncate mt-0.5">Completed with Elena, Marcus & Kenji</span>
                </div>
              </div>
              <button aria-label="Details" className="text-zinc-500 hover:text-zinc-300 p-1.5 transition-colors shrink-0">
                <span className="material-symbols-outlined text-[20px]">chevron_right</span>
              </button>
            </div>

            {/* Stop 2: Live Entry (Active Highlight) */}
            <div className="relative p-4 rounded-2xl bg-gradient-to-r from-[#171722] to-[#121219] border border-violet-500/40 shadow-lg shadow-violet-950/30 flex items-center justify-between gap-3 overflow-hidden">
              <div className="absolute left-0 inset-y-0 w-1.5 bg-gradient-to-b from-violet-400 via-violet-600 to-indigo-500 shadow-[0_0_10px_#a78bfa]" />
              <div className="flex items-center gap-3 min-w-0 pl-1.5">
                <div className="w-10 h-10 rounded-xl bg-violet-500/20 text-violet-300 border border-violet-500/35 flex items-center justify-center shrink-0 shadow-sm">
                  <span className="material-symbols-outlined text-[20px]">temple_buddhist</span>
                </div>
                <div className="flex flex-col min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-[12px] text-violet-300 font-bold">11:00 AM</span>
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-violet-500/25 border border-violet-500/40 text-violet-200 uppercase tracking-wide">
                      Live Entry
                    </span>
                  </div>
                  <p className="text-[14px] font-bold text-white truncate leading-snug">Tenryu-ji Temple & Gardens</p>
                  <div className="flex items-center gap-1.5 text-[12px] text-violet-300/90 font-medium mt-0.5">
                    <span className="material-symbols-outlined text-[14px] text-violet-400">confirmation_number</span>
                    <span className="truncate">4x Group e-Tickets attached</span>
                  </div>
                </div>
              </div>
              <button
                onClick={() => setShowTicketsModal(true)}
                className="px-3.5 py-2 rounded-xl bg-violet-600 hover:bg-violet-500 active:scale-95 text-white font-bold text-[12px] shrink-0 shadow-[0_2px_12px_rgba(139,92,246,0.4)] border border-violet-400/40 transition-all flex items-center gap-1"
              >
                <span>Tickets</span>
              </button>
            </div>

            {/* Stop 3: Food Tour */}
            <div className="p-4 rounded-2xl bg-[#121217] border border-white/[0.06] flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <div className="w-10 h-10 rounded-xl bg-[#1a1a24] text-amber-400 border border-white/[0.08] flex items-center justify-center shrink-0">
                  <span className="material-symbols-outlined text-[20px]">ramen_dining</span>
                </div>
                <div className="flex flex-col min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-[12px] text-zinc-400 font-medium">01:15 PM</span>
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-500/15 border border-amber-500/30 text-amber-300 uppercase tracking-wide">
                      Food Tour
                    </span>
                  </div>
                  <p className="text-[14px] font-semibold text-zinc-200 truncate leading-snug">Nishiki Market Street Feast</p>
                  <span className="text-[12px] text-zinc-500 truncate mt-0.5">Chef Morimoto table reserved (Table for 4)</span>
                </div>
              </div>
              <button aria-label="Details" className="text-zinc-500 hover:text-zinc-300 p-1.5 transition-colors shrink-0">
                <span className="material-symbols-outlined text-[20px]">chevron_right</span>
              </button>
            </div>

            {/* View Full 7-Day Schedule Button */}
            <Link
              href="/planner"
              className="mt-1 py-3 px-4 rounded-xl bg-[#121217] hover:bg-[#181822] border border-white/[0.08] text-violet-300 font-semibold text-[13px] flex items-center justify-center gap-2 transition-all"
            >
              <span>See full 7-day schedule (8 more activities)</span>
              <span className="material-symbols-outlined text-[17px]">arrow_forward</span>
            </Link>
          </section>
        </div>
      </main>

      {/* Bottom Navigation */}
      <MobileNav />
    </div>
  );
}
