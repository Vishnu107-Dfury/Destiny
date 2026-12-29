"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

export default function GPSNavigationPage() {
  const router = useRouter();
  const [voiceActive, setVoiceActive] = useState(true);
  const [is3DMode, setIs3DMode] = useState(false);
  const [toastMsg, setToastMsg] = useState<{ text: string; icon: string } | null>(null);
  const [showPassesModal, setShowPassesModal] = useState(false);

  const triggerToast = (text: string, icon = "check_circle") => {
    setToastMsg({ text, icon });
    setTimeout(() => setToastMsg(null), 2600);
  };

  return (
    <div className="relative min-h-screen bg-[#09090b] text-[#fafafa] flex flex-col font-sans select-none selection:bg-purple-500/30">
      {/* Pinned Mobile Header with Back Button */}
      <header className="fixed top-0 left-0 right-0 max-w-[430px] mx-auto z-50 bg-[#0c0c0f]/80 backdrop-blur-xl pt-safe shadow-[0_1px_8px_rgba(0,0,0,0.4)] border-b border-zinc-800/60">
        <div className="h-16 px-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <button
              aria-label="Go back"
              onClick={() => router.back()}
              className="w-11 h-11 flex items-center justify-center rounded-full text-white hover:bg-zinc-800 active:scale-95 transition-all"
            >
              <span className="material-symbols-outlined text-xl">arrow_back_ios_new</span>
            </button>
            <img
              alt="Destiny Logo"
              className="h-7 w-auto object-contain"
              src="/brand/destiny-logo.png"
            />
            <h1 className="text-sm font-semibold tracking-tight uppercase text-white truncate max-w-[150px]">
              GPS Navigation
            </h1>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => triggerToast("RTK GPS Beacon is broadcasting on 433MHz", "radar")}
              aria-label="Notifications"
              className="w-11 h-11 flex items-center justify-center rounded-full text-zinc-400 hover:text-white hover:bg-zinc-800 transition-colors"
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

      {/* Toast Notification */}
      {toastMsg && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/50 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-violet-400 text-lg">{toastMsg.icon}</span>
            <span className="text-xs text-zinc-200 font-medium">{toastMsg.text}</span>
          </div>
          <button onClick={() => setToastMsg(null)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* VIP Passes Modal */}
      {showPassesModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-[#121217] border border-violet-500/40 rounded-2xl max-w-sm w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between">
              <h3 className="font-bold text-white text-base flex items-center gap-2">
                <span className="material-symbols-outlined text-violet-400">confirmation_number</span>
                4x Tenryu-ji VIP E-Tickets
              </h3>
              <button onClick={() => setShowPassesModal(false)} className="text-zinc-400 hover:text-white">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>
            <div className="p-4 bg-zinc-950 rounded-xl border border-zinc-800 text-center space-y-3">
              <span className="text-xs text-zinc-400 uppercase tracking-widest font-mono">TICKET ID: TEN-9921-VIP</span>
              <div className="h-32 bg-white/5 border border-dashed border-violet-400/40 rounded-xl flex flex-col items-center justify-center p-2">
                <span className="text-sm font-mono tracking-widest text-violet-300">█║▌║█║▌│║▌║▌█</span>
                <span className="text-[11px] text-zinc-400 mt-2">North Gate Priority Lane Scanner</span>
              </div>
              <p className="text-xs text-emerald-400 font-medium">Valid for Elena, Marcus, Kenji &amp; Sophie</p>
            </div>
            <button
              onClick={() => setShowPassesModal(false)}
              className="w-full py-2.5 rounded-xl bg-violet-600 hover:bg-violet-500 text-white font-semibold text-xs transition"
            >
              Done
            </button>
          </div>
        </div>
      )}

      {/* Main Content */}
      <main className="flex flex-col relative w-full pt-16 bg-[#09090b] min-h-screen">
        <div className="flex flex-col w-full relative select-none overflow-hidden pb-8">
          {/* Interactive Navigation Container */}
          <div className="relative w-full px-4 pt-3 space-y-3">
            {/* Top Maneuver HUD Card */}
            <div className="relative w-full bg-[#121217] border border-zinc-800/80 rounded-xl p-4 shadow-xl overflow-hidden">
              <div className="absolute -top-10 left-1/4 w-40 h-20 bg-violet-500/20 blur-2xl pointer-events-none rounded-full" />
              <div className="flex items-start justify-between gap-3 relative z-10">
                {/* Turn Direction Icon Frame */}
                <div className="flex-shrink-0 w-14 h-14 rounded-xl bg-violet-600/20 border border-violet-500/30 flex flex-col items-center justify-center text-violet-300 p-2">
                  <span className="material-symbols-outlined text-3xl leading-none">turn_right</span>
                  <span className="text-[10px] font-semibold tracking-wider uppercase mt-1 text-violet-200">140m</span>
                </div>
                {/* Maneuver Prompts */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-950/80 border border-emerald-500/40 text-emerald-300 tracking-wide">
                      ON TRACK
                    </span>
                    <span className="text-xs text-zinc-400">+4m buffer</span>
                  </div>
                  <h2 className="text-base font-semibold text-white tracking-tight mt-0.5 leading-snug truncate">
                    Turn Right onto Saga-Tenryuji North Lane
                  </h2>
                  <div className="flex items-center gap-1.5 mt-1 text-xs text-zinc-400 truncate">
                    <span className="material-symbols-outlined text-sm text-zinc-500">straight</span>
                    <span>Then 40m straight to Ticketing Kiosk</span>
                  </div>
                </div>
                {/* Mute / Voice Quick Toggle */}
                <button
                  onClick={() => {
                    setVoiceActive(!voiceActive);
                    triggerToast(voiceActive ? "Voice guidance muted" : "Voice guidance resumed", voiceActive ? "volume_off" : "volume_up");
                  }}
                  aria-label="Toggle voice guidance"
                  className="flex-shrink-0 w-9 h-9 rounded-full bg-zinc-800 border border-zinc-700/80 text-zinc-300 flex items-center justify-center hover:text-white active:scale-95 transition-transform"
                >
                  <span className="material-symbols-outlined text-lg">
                    {voiceActive ? "volume_up" : "volume_off"}
                  </span>
                </button>
              </div>

              {/* Real-time GPS Telemetry Status Strip */}
              <div className="mt-3.5 pt-2.5 bg-zinc-950/70 border border-zinc-800/80 rounded-lg px-2.5 py-1.5 flex items-center justify-between text-[11px] text-zinc-400">
                <div className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-emerald-400 animate-ping" />
                  <span className="font-medium text-emerald-400">RTK GPS Live</span>
                </div>
                <div className="flex items-center gap-3">
                  <span className="font-mono">
                    Pace: <span className="text-white font-semibold">4.1 km/h</span>
                  </span>
                  <span className="text-zinc-600">•</span>
                  <span className="font-mono">
                    Accuracy: <span className="text-white font-semibold">±0.4m</span>
                  </span>
                </div>
              </div>
            </div>

            {/* Stylized Dark Vector Map Surface */}
            <div
              className={`relative w-full h-[360px] bg-[#09090b] rounded-xl overflow-hidden shadow-2xl border border-zinc-800/80 transition-transform duration-500 ${
                is3DMode ? "perspective-[600px] rotate-x-[20deg]" : ""
              }`}
            >
              {/* Full vector map illustration */}
              <svg className="absolute inset-0 w-full h-full" fill="none" viewBox="0 0 380 360" xmlns="http://www.w3.org/2000/svg">
                <defs>
                  <linearGradient gradientUnits="userSpaceOnUse" id="routeGlow" x1="50" x2="310" y1="310" y2="70">
                    <stop offset="0%" stopColor="#8b5cf6" />
                    <stop offset="50%" stopColor="#a78bfa" />
                    <stop offset="100%" stopColor="#c4b5fd" />
                  </linearGradient>
                  <linearGradient id="flashlightCone" x1="0%" x2="0%" y1="100%" y2="0%">
                    <stop offset="0%" stopColor="#a78bfa" stopOpacity="0.35" />
                    <stop offset="100%" stopColor="#a78bfa" stopOpacity="0.0" />
                  </linearGradient>
                  <filter height="140%" id="neonGlow" width="140%" x="-20%" y="-20%">
                    <feGaussianBlur result="blur" stdDeviation="3" />
                    <feMerge>
                      <feMergeNode in="blur" />
                      <feMergeNode in="SourceGraphic" />
                    </feMerge>
                  </filter>
                </defs>

                {/* Base Landmass Contours & Landmark Parcels */}
                <path d="M220 30 H360 V150 H200 L220 30Z" fill="#18181b" opacity="0.8" />
                <text fill="#71717a" fontFamily="Geist" fontSize="9" fontWeight="600" letterSpacing="0.08em" x="235" y="55">
                  TENRYU-JI TEMPLE GROUNDS
                </text>
                <path d="M240 68 H330 V130 H240 Z" fill="#1e1e22" opacity="0.6" rx="4" />
                <text fill="#a78bfa" fontFamily="Geist" fontSize="10" fontWeight="600" x="250" y="88">
                  Zen Sogenchi Pond
                </text>

                {/* Arashiyama Bamboo Grove Area */}
                <path d="M15 40 H160 V120 H35 L15 40Z" fill="#065f46" opacity="0.18" />
                <text fill="#34d399" fontFamily="Geist" fontSize="9" fontWeight="600" letterSpacing="0.04em" x="25" y="62">
                  ARASHIYAMA BAMBOO GROVE
                </text>

                {/* Katsura River Strip */}
                <path d="M-10 320 C90 310, 180 340, 390 320 L390 370 L-10 370 Z" fill="#0c1726" opacity="0.9" />
                <text fill="#38bdf8" fontFamily="Geist" fontSize="9" fontWeight="500" letterSpacing="0.15em" x="150" y="345">
                  KATSURA RIVER (OI-GAWA)
                </text>

                {/* Secondary Road Grid */}
                <g opacity="0.7" stroke="#27272a" strokeLinecap="round" strokeLinejoin="round" strokeWidth="5">
                  <line x1="20" x2="360" y1="210" y2="210" />
                  <line x1="120" x2="120" y1="340" y2="40" />
                  <line x1="230" x2="230" y1="330" y2="150" />
                  <line x1="120" x2="360" y1="120" y2="120" />
                  <line x1="20" x2="120" y1="90" y2="90" />
                </g>

                {/* Destination Perimeter Marker */}
                <circle cx="285" cy="98" fill="#a78bfa" fillOpacity="0.15" r="14" />
                <circle cx="285" cy="98" fill="#7c3aed" fillOpacity="0.4" r="8" />
                <circle cx="285" cy="98" fill="#a78bfa" r="4" />
                <text fill="#ede9fe" fontFamily="Geist" fontSize="10" fontWeight="700" x="258" y="125">
                  North Kiosk
                </text>

                {/* Navigation Active Trajectory: Glowing Neon Polyline */}
                <path
                  d="M 65 290 L 120 290 L 120 180 L 260 180 L 260 100 L 285 98"
                  filter="url(#neonGlow)"
                  stroke="#a78bfa"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth="6"
                />

                {/* Center Route Arrow Guidance Overlays */}
                <path d="M 90 287 L 95 290 L 90 293" stroke="#0a0012" strokeLinecap="round" strokeWidth="2" />
                <path d="M 117 235 L 120 230 L 123 235" stroke="#0a0012" strokeLinecap="round" strokeWidth="2" />
                <path d="M 180 177 L 185 180 L 180 183" stroke="#0a0012" strokeLinecap="round" strokeWidth="2" />
                <path d="M 257 145 L 260 140 L 263 145" stroke="#0a0012" strokeLinecap="round" strokeWidth="2" />

                {/* User Orientation Beam (Flashlight Cone) */}
                <polygon fill="url(#flashlightCone)" points="120,200 85,130 155,130" />

                {/* User Pulsing Beacon Location */}
                <circle cx="120" cy="200" fill="#a78bfa" fillOpacity="0.25" r="16">
                  <animate attributeName="r" dur="2.4s" repeatCount="indefinite" values="10;22;10" />
                  <animate attributeName="opacity" dur="2.4s" repeatCount="indefinite" values="0.8;0.1;0.8" />
                </circle>
                <circle cx="120" cy="200" fill="#fafafa" r="7" stroke="#7c3aed" strokeWidth="2.5" />

                {/* Live Expedition Friend Markers */}
                {/* Sophie (+45m ahead on route) */}
                <g transform="translate(190, 168)">
                  <circle cx="12" cy="12" fill="#18181b" r="10" stroke="#34d399" strokeWidth="1.5" />
                  <text fill="#34d399" fontFamily="Geist" fontSize="8" fontWeight="700" textAnchor="middle" x="12" y="15">
                    S
                  </text>
                  <rect fill="#121215" height="12" opacity="0.95" rx="3" width="40" x="-8" y="-14" />
                  <text fill="#fafafa" fontFamily="Geist" fontSize="7" fontWeight="500" textAnchor="middle" x="12" y="-5">
                    Sophie · +45m
                  </text>
                </g>

                {/* Marcus (-35m behind) */}
                <g transform="translate(108, 255)">
                  <circle cx="12" cy="12" fill="#18181b" r="10" stroke="#71717a" strokeWidth="1.5" />
                  <text fill="#a1a1aa" fontFamily="Geist" fontSize="8" fontWeight="700" textAnchor="middle" x="12" y="15">
                    M
                  </text>
                  <rect fill="#121215" height="12" opacity="0.95" rx="3" width="36" x="-6" y="-14" />
                  <text fill="#a1a1aa" fontFamily="Geist" fontSize="7" fontWeight="500" textAnchor="middle" x="12" y="-5">
                    Marcus · -35m
                  </text>
                </g>

                {/* Kenji (Arrived at Gate) */}
                <g transform="translate(273, 66)">
                  <circle cx="12" cy="12" fill="#18181b" r="10" stroke="#c4b5fd" strokeWidth="1.5" />
                  <text fill="#c4b5fd" fontFamily="Geist" fontSize="8" fontWeight="700" textAnchor="middle" x="12" y="15">
                    K
                  </text>
                  <rect fill="#121215" height="12" opacity="0.95" rx="3" width="44" x="-10" y="-14" />
                  <text fill="#c4b5fd" fontFamily="Geist" fontSize="7" fontWeight="500" textAnchor="middle" x="12" y="-5">
                    Kenji @ Gate
                  </text>
                </g>
              </svg>

              {/* Map Floating Tactical Controls (Right Stack) */}
              <div className="absolute right-3 top-3 flex flex-col gap-2 z-10">
                <button
                  onClick={() => triggerToast("Locked to RTK Sub-meter GPS beacon (±0.4m)", "gps_fixed")}
                  aria-label="Recenter map on GPS"
                  className="w-10 h-10 rounded-lg bg-[#121217]/90 border border-zinc-700/60 backdrop-blur-md text-white flex items-center justify-center shadow-lg active:scale-95 transition-transform"
                >
                  <span className="material-symbols-outlined text-xl text-violet-400">my_location</span>
                </button>
                <button
                  onClick={() => {
                    setIs3DMode(!is3DMode);
                    triggerToast(is3DMode ? "2D Top-Down View" : "3D Perspective Mode");
                  }}
                  aria-label="Toggle 3D tilt perspective"
                  className="w-10 h-10 rounded-lg bg-[#121217]/90 border border-zinc-700/60 backdrop-blur-md text-zinc-300 hover:text-white flex items-center justify-center shadow-lg active:scale-95 transition-transform"
                >
                  <span className="text-[11px] font-mono font-bold tracking-tighter">3D</span>
                </button>
                <button
                  onClick={() => triggerToast("Heading locked North (0° Azimuth)", "explore")}
                  aria-label="Compass view heading north"
                  className="w-10 h-10 rounded-lg bg-[#121217]/90 border border-zinc-700/60 backdrop-blur-md text-zinc-300 hover:text-white flex items-center justify-center shadow-lg active:scale-95 transition-transform"
                >
                  <span className="material-symbols-outlined text-lg text-violet-300">explore</span>
                </button>
              </div>

              {/* Live Speed & Heading Pill (Bottom-left map overlay) */}
              <div className="absolute left-3 bottom-3 z-10 bg-[#121217]/90 border border-zinc-800 backdrop-blur-md px-3 py-1.5 rounded-lg flex items-center gap-2 text-xs shadow-md">
                <span className="text-[11px] font-mono text-emerald-400 font-medium">NE 38°</span>
                <span className="text-zinc-500">•</span>
                <span className="text-[11px] font-mono text-white">Elev 42m</span>
              </div>
            </div>

            {/* Finzo Radar Intelligence Pill */}
            <div className="relative w-full bg-[#121217] border border-zinc-800/80 rounded-xl p-3 shadow-lg flex items-center gap-3">
              <div className="relative flex-shrink-0 w-12 h-12 rounded-full bg-zinc-900 border border-violet-500/30 overflow-hidden flex items-center justify-center shadow-md">
                <img
                  alt="Finzo AI mascot icon"
                  className="w-full h-full object-cover animate-finzo-float"
                  src="/brand/finzo-flamingo.png"
                />
                <span className="absolute bottom-0 right-0 w-3 h-3 bg-emerald-400 rounded-full ring-2 ring-[#121217]" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between gap-1">
                  <div className="flex items-center gap-1.5">
                    <span className="text-[11px] font-bold tracking-wider uppercase text-violet-400">
                      Finzo Radar Intel
                    </span>
                    <span className="text-[10px] text-emerald-300 bg-emerald-950/60 border border-emerald-500/30 px-1.5 py-0.2 rounded font-medium">
                      Live
                    </span>
                  </div>
                  <span className="text-[10px] font-mono text-violet-200 bg-violet-500/10 border border-violet-500/20 px-2 py-0.5 rounded-full">
                    ☀️ 21°C
                  </span>
                </div>
                <p className="text-xs text-zinc-300 leading-snug mt-1">
                  North Gate kiosk queue:{" "}
                  <span className="text-emerald-400 font-semibold">4 mins</span>. South Gate congested (18 mins). Proceed on current path.
                </p>
                <div className="flex items-center gap-2 mt-1.5 text-[10px] text-zinc-500 font-mono">
                  <span className="flex items-center gap-1 text-zinc-400">
                    <span>Visibility 10km</span>
                    <span>•</span>
                    <span>Clear Skies Navigation Mode</span>
                  </span>
                </div>
              </div>
            </div>

            {/* Arrival & Journey Telemetry Metrics Bar */}
            <div className="grid grid-cols-3 gap-2 w-full">
              <div className="bg-[#121217] border border-zinc-800/80 rounded-lg p-3 text-center">
                <div className="text-[11px] font-medium text-zinc-400 uppercase tracking-wider">Arrival</div>
                <div className="text-lg font-bold text-white tracking-tight mt-0.5 font-mono">
                  11:00 <span className="text-xs text-zinc-500 font-normal">AM</span>
                </div>
              </div>
              <div className="bg-[#121217] border border-zinc-800/80 rounded-lg p-3 text-center">
                <div className="text-[11px] font-medium text-zinc-400 uppercase tracking-wider">Remaining</div>
                <div className="text-lg font-bold text-violet-400 tracking-tight mt-0.5 font-mono">
                  11 <span className="text-xs text-violet-300 font-normal">mins</span>
                </div>
              </div>
              <div className="bg-[#121217] border border-zinc-800/80 rounded-lg p-3 text-center">
                <div className="text-[11px] font-medium text-zinc-400 uppercase tracking-wider">Distance</div>
                <div className="text-lg font-bold text-white tracking-tight mt-0.5 font-mono">
                  850 <span className="text-xs text-zinc-500 font-normal">m</span>
                </div>
              </div>
            </div>

            {/* Expedition Action Sheet & Group Sync Hub */}
            <div className="w-full bg-[#121217] border border-zinc-800/80 rounded-xl p-4 shadow-xl space-y-3.5">
              {/* Group Passes Banner */}
              <div className="flex items-center justify-between p-3 rounded-lg bg-zinc-950/70 border border-zinc-800">
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded-lg bg-violet-500/10 border border-violet-500/20 text-violet-400 flex items-center justify-center">
                    <span className="material-symbols-outlined text-xl">confirmation_number</span>
                  </div>
                  <div>
                    <div className="text-xs font-semibold text-white">4x VIP Group E-Tickets Attached</div>
                    <div className="text-[11px] text-emerald-400 font-medium">Fast-track QR ready for gate scanner</div>
                  </div>
                </div>
                <button
                  onClick={() => setShowPassesModal(true)}
                  className="px-3 py-1.5 rounded-lg bg-violet-400 text-[#0a0012] text-xs font-semibold hover:bg-violet-300 active:scale-95 transition-all shadow-sm"
                >
                  View Passes
                </button>
              </div>

              {/* Sync Status Indicator */}
              <div className="flex items-center justify-between text-xs px-1 text-zinc-400">
                <div className="flex items-center gap-2">
                  <span className="material-symbols-outlined text-sm text-emerald-400">groups</span>
                  <span>
                    Expedition Sync: <strong className="text-white font-medium">All 4 members within 60m</strong>
                  </span>
                </div>
                <span className="text-[11px] font-mono text-emerald-400 font-bold">100% OK</span>
              </div>

              {/* Tactical Quick Action Command Bar */}
              <div className="grid grid-cols-3 gap-2 pt-1">
                {/* Add Stop */}
                <button
                  onClick={() => triggerToast("Added waypoint: Saga-Arashiyama Scenic Stop", "add_location_alt")}
                  className="flex flex-col items-center justify-center gap-1 py-2.5 px-2 rounded-lg bg-zinc-900 border border-zinc-800 hover:bg-zinc-800 text-white active:scale-95 transition-all"
                >
                  <span className="material-symbols-outlined text-lg text-violet-400">add_location_alt</span>
                  <span className="text-[11px] font-medium">Add Stop</span>
                </button>

                {/* Share ETA */}
                <button
                  onClick={() => triggerToast("Live ETA (11:00 AM) shared with Expedition group", "share_location")}
                  className="flex flex-col items-center justify-center gap-1 py-2.5 px-2 rounded-lg bg-zinc-900 border border-zinc-800 hover:bg-zinc-800 text-white active:scale-95 transition-all"
                >
                  <span className="material-symbols-outlined text-lg text-violet-400">share_location</span>
                  <span className="text-[11px] font-medium">Share ETA</span>
                </button>

                {/* End Route */}
                <button
                  onClick={() => {
                    triggerToast("Navigation route ended. Returning to Trips Hub...", "check_circle");
                    setTimeout(() => router.push("/trips"), 1200);
                  }}
                  className="flex flex-col items-center justify-center gap-1 py-2.5 px-2 rounded-lg bg-rose-950/60 border border-rose-500/30 text-rose-300 hover:bg-rose-900/60 active:scale-95 transition-all"
                >
                  <span className="material-symbols-outlined text-lg text-rose-400">close</span>
                  <span className="text-[11px] font-medium text-rose-300">End Route</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
