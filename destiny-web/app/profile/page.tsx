"use client";

import React, { useState } from "react";
import Link from "next/link";
import { MobileNav } from "@/components/MobileNav";

export default function MemberProfileSettingsPage() {
  const [voiceGuidance, setVoiceGuidance] = useState(true);
  const [crowdAlerts, setCrowdAlerts] = useState(true);
  const [smartRoutes, setSmartRoutes] = useState(true);
  const [beaconPrivacy, setBeaconPrivacy] = useState(true);
  const [pingStatus, setPingStatus] = useState<string | null>(null);

  const handlePingFinzo = () => {
    setPingStatus("Beep-Boop! 🦩 Finzo is fully synced with all 4 beacons.");
    setTimeout(() => setPingStatus(null), 3000);
  };

  const locateBuddy = (name: string, dist: string) => {
    setPingStatus(`Targeting ${name}: GPS Beacon signal strength 98% (${dist})`);
    setTimeout(() => setPingStatus(null), 3000);
  };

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
              <span className="text-sm font-medium tracking-tight text-zinc-400 truncate max-w-[130px]">Profile</span>
            </div>
          </Link>
          <div className="flex items-center gap-2">
            <button
              onClick={() => {
                setPingStatus("Expedition vault is synchronized across 4 devices.");
                setTimeout(() => setPingStatus(null), 3000);
              }}
              aria-label="Notifications"
              className="w-11 h-11 flex items-center justify-center rounded-full text-zinc-400 hover:text-white hover:bg-zinc-900 transition-colors"
            >
              <span className="material-symbols-outlined text-xl">notifications</span>
            </button>
            <div className="relative flex items-center justify-center p-0.5 rounded-full ring-1 ring-violet-400/40">
              <img
                alt="Profile"
                className="w-8 h-8 rounded-full object-cover"
                src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
              />
            </div>
          </div>
        </div>
      </header>

      {/* Action Toast Alert */}
      {pingStatus && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/50 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-violet-400 text-lg">check_circle</span>
            <span className="text-xs text-zinc-200 font-medium">{pingStatus}</span>
          </div>
          <button onClick={() => setPingStatus(null)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* Main Content */}
      <main className="flex flex-col relative w-full pt-16 pb-24 bg-[#09090b] min-h-screen">
        <div className="flex flex-col w-full px-4 pt-2 pb-6 space-y-6">
          {/* User Hero Profile Card */}
          <section className="relative overflow-hidden rounded-xl bg-[#121217] border border-zinc-800/80 p-5 shadow-lg">
            <div className="absolute -right-8 -top-8 w-36 h-36 bg-violet-500/10 rounded-full blur-2xl pointer-events-none" />
            <div className="relative flex items-center gap-4">
              <div className="relative">
                <img
                  alt="Elena Rostova"
                  className="w-16 h-16 rounded-full object-cover shadow-sm shadow-violet-500/30"
                  src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
                />
                <span className="absolute bottom-0 right-0 w-4 h-4 rounded-full bg-emerald-400 flex items-center justify-center">
                  <span className="w-2 h-2 rounded-full bg-[#09090b]" />
                </span>
              </div>
              <div className="flex flex-col min-w-0">
                <div className="flex items-center gap-2">
                  <h2 className="text-base font-semibold text-white truncate">Elena Rostova</h2>
                  <span className="material-symbols-outlined text-violet-400 text-[17px]">verified</span>
                </div>
                <p className="text-xs text-violet-300 font-medium mt-0.5">Expedition Lead • Pro Traveler</p>
                <span className="text-[11px] text-zinc-400 flex items-center gap-1 mt-1 truncate">
                  <span className="material-symbols-outlined text-xs text-zinc-500">location_on</span>
                  Kyoto Autumn Expedition 2024
                </span>
              </div>
            </div>

            {/* Quick Stats Metric Strip */}
            <div className="grid grid-cols-3 gap-2 mt-5 pt-4 bg-zinc-950/70 border border-zinc-800/80 rounded-lg p-2.5">
              <div className="flex flex-col items-center justify-center text-center">
                <span className="text-sm font-bold text-white font-mono">4</span>
                <span className="text-[10px] text-zinc-400 font-medium">Party Sync</span>
              </div>
              <div className="flex flex-col items-center justify-center text-center">
                <span className="text-sm font-bold text-white font-mono">Day 7</span>
                <span className="text-[10px] text-zinc-400 font-medium">in Kyoto</span>
              </div>
              <div className="flex flex-col items-center justify-center text-center">
                <span className="text-sm font-bold text-violet-400 font-mono">14</span>
                <span className="text-[10px] text-zinc-400 font-medium">Shared Bills</span>
              </div>
            </div>
          </section>

          {/* Expedition Party Sync */}
          <section className="flex flex-col space-y-3">
            <div className="flex items-center justify-between px-1">
              <div className="flex items-center gap-2">
                <span className="material-symbols-outlined text-violet-400 text-base">radar</span>
                <h3 className="text-xs font-semibold uppercase tracking-wider text-white">Travel Buddies (4 Synced)</h3>
              </div>
              <button
                onClick={() => {
                  setPingStatus("Companion beacon status: Elena, Marcus, Kenji & Sophie are in range.");
                  setTimeout(() => setPingStatus(null), 3000);
                }}
                className="text-xs font-medium text-violet-300 hover:text-white transition-colors py-1 px-2.5 rounded-md bg-[#121217] hover:bg-zinc-800 flex items-center gap-1 border border-zinc-800"
              >
                <span>Manage</span>
                <span className="material-symbols-outlined text-xs">arrow_forward_ios</span>
              </button>
            </div>

            <div className="bg-[#121217] border border-zinc-800/80 rounded-xl p-3 flex flex-col space-y-2.5">
              {/* Member 1: Elena (Self) */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-900/60 border border-zinc-800/60">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative">
                    <img
                      alt="Elena"
                      className="w-9 h-9 rounded-full object-cover"
                      src="https://lh3.googleusercontent.com/aida-public/AB6AXuCaCkjT-qMQKx4PgPgCZvqQ7-IH_Fh2BvjO2RNUksKxKlAkONf-mbfC-gqLD3Tx9kEV1Ku6KOnLUIrNT6olPZjP_VJbeMF5J9d6u8qoPjKK1O2BTeaiuqr8Aq7dkeOAHUaWuYXUwqD8wvl3mUTkLkyks4o1IN_gOkXKJU61JdHKuMNf0cSwuBAEnHYiAbklq_zRIemYebeVgy4B41oKowNraj2TZ4z9txSIzuhfeBE"
                    />
                    <span className="absolute -top-0.5 -right-0.5 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <div className="flex items-center gap-1.5">
                      <span className="text-xs font-medium text-white truncate">Elena Rostova</span>
                      <span className="text-[9px] px-1.5 py-0.2 rounded bg-violet-500/20 text-violet-300 font-medium tracking-tight">
                        You
                      </span>
                    </div>
                    <span className="text-[10px] text-emerald-400 flex items-center gap-1">
                      <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                      Organizer • Beacon Broadcast
                    </span>
                  </div>
                </div>
                <span className="text-[11px] font-mono text-zinc-400 font-medium px-2 py-0.5 bg-zinc-950 border border-zinc-800 rounded">
                  Host
                </span>
              </div>

              {/* Member 2: Marcus Vance */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/40 hover:bg-zinc-900 transition-colors">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative w-9 h-9 rounded-full bg-zinc-800 flex items-center justify-center text-xs font-bold text-violet-300">
                    MV
                    <span className="absolute -top-0.5 -right-0.5 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-xs font-medium text-white truncate">Marcus Vance</span>
                    <span className="text-[10px] text-zinc-400 flex items-center gap-1">
                      <span className="material-symbols-outlined text-[11px] text-emerald-400">near_me</span>
                      Beacon active • 35m away
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => locateBuddy("Marcus Vance", "35m away")}
                  aria-label="Locate Marcus"
                  className="w-7 h-7 flex items-center justify-center rounded-full bg-zinc-800 text-zinc-400 hover:text-violet-300 transition-colors"
                >
                  <span className="material-symbols-outlined text-[15px]">my_location</span>
                </button>
              </div>

              {/* Member 3: Kenji Sato */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/40 hover:bg-zinc-900 transition-colors">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative w-9 h-9 rounded-full bg-zinc-800 flex items-center justify-center text-xs font-bold text-violet-200">
                    KS
                    <span className="absolute -top-0.5 -right-0.5 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-xs font-medium text-white truncate">Kenji Sato</span>
                    <span className="text-[10px] text-zinc-400 flex items-center gap-1">
                      <span className="material-symbols-outlined text-[11px] text-emerald-400">near_me</span>
                      Beacon active • At gate
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => locateBuddy("Kenji Sato", "At gate")}
                  aria-label="Locate Kenji"
                  className="w-7 h-7 flex items-center justify-center rounded-full bg-zinc-800 text-zinc-400 hover:text-violet-300 transition-colors"
                >
                  <span className="material-symbols-outlined text-[15px]">my_location</span>
                </button>
              </div>

              {/* Member 4: Sophie Chang */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/40 hover:bg-zinc-900 transition-colors">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="relative w-9 h-9 rounded-full bg-zinc-800 flex items-center justify-center text-xs font-bold text-violet-300">
                    SC
                    <span className="absolute -top-0.5 -right-0.5 w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-xs font-medium text-white truncate">Sophie Chang</span>
                    <span className="text-[10px] text-zinc-400 flex items-center gap-1">
                      <span className="material-symbols-outlined text-[11px] text-emerald-400">near_me</span>
                      Beacon active • 45m away
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => locateBuddy("Sophie Chang", "45m away")}
                  aria-label="Locate Sophie"
                  className="w-7 h-7 flex items-center justify-center rounded-full bg-zinc-800 text-zinc-400 hover:text-violet-300 transition-colors"
                >
                  <span className="material-symbols-outlined text-[15px]">my_location</span>
                </button>
              </div>
            </div>
          </section>

          {/* Finzo Assistant Settings Card */}
          <section className="bg-[#121217] border border-zinc-800/80 rounded-xl p-4 flex flex-col space-y-3 relative overflow-hidden">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="relative w-12 h-12 rounded-xl bg-violet-600/15 border border-violet-500/30 flex items-center justify-center overflow-hidden flex-shrink-0 shadow-md shadow-violet-950/40">
                  <img
                    alt="Finzo AI Mascot"
                    className="w-full h-full object-cover animate-finzo-float"
                    src="/brand/finzo-flamingo.png"
                  />
                  <span className="absolute -bottom-0.5 -right-0.5 w-3 h-3 rounded-full bg-emerald-400 ring-2 ring-[#121217] flex items-center justify-center">
                    <span className="w-1.5 h-1.5 rounded-full bg-[#121217] animate-pulse" />
                  </span>
                </div>
                <div className="flex flex-col min-w-0">
                  <div className="flex items-center gap-1.5">
                    <h3 className="text-xs font-semibold text-white">Finzo Companion AI</h3>
                    <span className="text-[9px] uppercase px-1.5 py-0.5 rounded bg-emerald-500/15 text-emerald-300 font-bold tracking-wider">
                      Live
                    </span>
                  </div>
                  <p className="text-[11px] text-emerald-400 flex items-center gap-1 font-medium truncate">
                    <span>☀️ Solar Visor / Weather Sync Live</span>
                    <span className="text-zinc-500 font-normal">• Scout Nav</span>
                  </p>
                </div>
              </div>
              <button
                onClick={handlePingFinzo}
                className="px-2.5 py-1 text-[11px] rounded bg-violet-500/20 hover:bg-violet-500/30 text-violet-300 font-medium transition-colors border border-violet-500/30"
                id="finzo-test-btn"
              >
                Ping Finzo
              </button>
            </div>

            <div className="space-y-2 pt-1">
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-2.5">
                  <span className="material-symbols-outlined text-sm text-violet-400">record_voice_over</span>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Voice Guidance Mode</span>
                    <span className="text-[10px] text-zinc-400">Spoken waypoint cues in earphone</span>
                  </div>
                </div>
                <button
                  onClick={() => setVoiceGuidance(!voiceGuidance)}
                  aria-checked={voiceGuidance}
                  className={`toggle-switch relative inline-flex h-5 w-9 shrink-0 cursor-pointer rounded-full transition-colors duration-200 ease-in-out focus:outline-none ${
                    voiceGuidance ? "bg-violet-400" : "bg-zinc-800"
                  }`}
                  role="switch"
                  type="button"
                >
                  <span
                    className={`pointer-events-none inline-block h-4 w-4 transform rounded-full bg-[#0a0012] shadow-sm transition duration-200 ease-in-out mt-0.5 ml-0.5 ${
                      voiceGuidance ? "translate-x-4" : "translate-x-0 bg-zinc-400"
                    }`}
                  />
                </button>
              </div>

              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-2.5">
                  <span className="material-symbols-outlined text-sm text-violet-400">groups_3</span>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Proactive Crowd Alerts</span>
                    <span className="text-[10px] text-zinc-400">Reroute around Fushimi Inari peak waves</span>
                  </div>
                </div>
                <button
                  onClick={() => setCrowdAlerts(!crowdAlerts)}
                  aria-checked={crowdAlerts}
                  className={`toggle-switch relative inline-flex h-5 w-9 shrink-0 cursor-pointer rounded-full transition-colors duration-200 ease-in-out focus:outline-none ${
                    crowdAlerts ? "bg-violet-400" : "bg-zinc-800"
                  }`}
                  role="switch"
                  type="button"
                >
                  <span
                    className={`pointer-events-none inline-block h-4 w-4 transform rounded-full bg-[#0a0012] shadow-sm transition duration-200 ease-in-out mt-0.5 ml-0.5 ${
                      crowdAlerts ? "translate-x-4" : "translate-x-0 bg-zinc-400"
                    }`}
                  />
                </button>
              </div>

              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-2.5">
                  <span className="material-symbols-outlined text-sm text-violet-400">alt_route</span>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Smart Route Suggestions</span>
                    <span className="text-[10px] text-zinc-400">Autonomous scenic tea house detour tips</span>
                  </div>
                </div>
                <button
                  onClick={() => setSmartRoutes(!smartRoutes)}
                  aria-checked={smartRoutes}
                  className={`toggle-switch relative inline-flex h-5 w-9 shrink-0 cursor-pointer rounded-full transition-colors duration-200 ease-in-out focus:outline-none ${
                    smartRoutes ? "bg-violet-400" : "bg-zinc-800"
                  }`}
                  role="switch"
                  type="button"
                >
                  <span
                    className={`pointer-events-none inline-block h-4 w-4 transform rounded-full bg-[#0a0012] shadow-sm transition duration-200 ease-in-out mt-0.5 ml-0.5 ${
                      smartRoutes ? "translate-x-4" : "translate-x-0 bg-zinc-400"
                    }`}
                  />
                </button>
              </div>
            </div>
          </section>

          {/* Trip Preferences & Settings Section */}
          <section className="flex flex-col space-y-2.5">
            <div className="flex items-center gap-2 px-1">
              <span className="material-symbols-outlined text-violet-400 text-base">tune</span>
              <h3 className="text-xs font-semibold uppercase tracking-wider text-white">Trip Preferences</h3>
            </div>
            <div className="bg-[#121217] border border-zinc-800/80 rounded-xl space-y-1.5 p-2">
              {/* Currency Display Setting */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-base">currency_exchange</span>
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Currency Conversion</span>
                    <span className="text-[10px] text-zinc-400">Primary: USD ($) • Live: JPY (¥154.2)</span>
                  </div>
                </div>
                <span className="text-xs font-mono font-medium text-violet-300 px-2 py-1 bg-zinc-900 border border-zinc-800 rounded">
                  USD / JPY
                </span>
              </div>

              {/* Offline Map Pack */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-emerald-400">
                    <span className="material-symbols-outlined text-base">download_done</span>
                  </div>
                  <div className="flex flex-col min-w-0">
                    <span className="text-xs font-medium text-white truncate">Offline Map Cache</span>
                    <span className="text-[10px] text-emerald-400 truncate">Kyoto Prefecture Pack (240 MB)</span>
                  </div>
                </div>
                <button
                  onClick={() => {
                    setPingStatus("Offline Map Cache re-verified for Kyoto precinct.");
                    setTimeout(() => setPingStatus(null), 3000);
                  }}
                  className="text-xs text-zinc-400 hover:text-white px-2 py-1 bg-zinc-900 border border-zinc-800 rounded"
                >
                  Updated
                </button>
              </div>

              {/* Privacy & GPS */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-base">location_searching</span>
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Party Beacon Privacy</span>
                    <span className="text-[10px] text-zinc-400">Precise GPS active for 4 members</span>
                  </div>
                </div>
                <button
                  onClick={() => setBeaconPrivacy(!beaconPrivacy)}
                  aria-checked={beaconPrivacy}
                  className={`toggle-switch relative inline-flex h-5 w-9 shrink-0 cursor-pointer rounded-full transition-colors duration-200 ease-in-out focus:outline-none ${
                    beaconPrivacy ? "bg-violet-400" : "bg-zinc-800"
                  }`}
                  role="switch"
                  type="button"
                >
                  <span
                    className={`pointer-events-none inline-block h-4 w-4 transform rounded-full bg-[#0a0012] shadow-sm transition duration-200 ease-in-out mt-0.5 ml-0.5 ${
                      beaconPrivacy ? "translate-x-4" : "translate-x-0 bg-zinc-400"
                    }`}
                  />
                </button>
              </div>

              {/* Emergency Contacts & Embassy */}
              <div
                onClick={() => {
                  setPingStatus("Emergency dialing: Osaka Consulate +81 6-6315-5900 | Police: 110 | Fire/Ambulance: 119");
                  setTimeout(() => setPingStatus(null), 4000);
                }}
                className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50 cursor-pointer hover:bg-zinc-900 transition-colors"
              >
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-base">contact_emergency</span>
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Emergency &amp; Consulate Info</span>
                    <span className="text-[10px] text-zinc-400">US Consulate Osaka • JP 110/119 quick dial</span>
                  </div>
                </div>
                <span className="material-symbols-outlined text-zinc-400 text-sm">chevron_right</span>
              </div>
            </div>
          </section>

          {/* Account & Appearance Controls */}
          <section className="flex flex-col space-y-2.5">
            <div className="flex items-center gap-2 px-1">
              <span className="material-symbols-outlined text-violet-400 text-base">settings</span>
              <h3 className="text-xs font-semibold uppercase tracking-wider text-white">System &amp; Account</h3>
            </div>
            <div className="bg-[#121217] border border-zinc-800/80 rounded-xl p-2 space-y-1.5">
              {/* Theme Appearance */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-base">dark_mode</span>
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Interface Appearance</span>
                    <span className="text-[10px] text-zinc-400">Obsidian Dark Violet active</span>
                  </div>
                </div>
                <span className="text-xs font-medium text-violet-300 bg-violet-500/10 border border-violet-500/20 px-2 py-0.5 rounded">
                  Obsidian
                </span>
              </div>

              {/* Destinies Sync Status */}
              <div className="flex items-center justify-between p-2 rounded-lg bg-zinc-950/50">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-zinc-900 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-base">cloud_sync</span>
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-medium text-white">Cloud Vault Sync</span>
                    <span className="text-[10px] text-zinc-400">Last synced 2 mins ago</span>
                  </div>
                </div>
                <span className="material-symbols-outlined text-emerald-400 text-sm">check_circle</span>
              </div>
            </div>
          </section>

          {/* Sign Out CTA */}
          <div className="pt-2">
            <button
              onClick={() => {
                setPingStatus("Session locked. Ready for next Kyoto journey!");
                setTimeout(() => setPingStatus(null), 3000);
              }}
              className="w-full h-11 flex items-center justify-center gap-2 rounded-xl bg-[#121217] border border-rose-500/30 text-rose-400 hover:bg-rose-950/30 active:scale-98 transition-colors font-medium text-xs"
            >
              <span className="material-symbols-outlined text-base">logout</span>
              <span>Sign Out of Kyoto Expedition</span>
            </button>
            <p className="text-center text-[10px] text-zinc-500 mt-3 font-mono">Destiny OS v2.4.1 • Kyoto Node 08</p>
          </div>
        </div>
      </main>

      {/* Bottom Navigation */}
      <MobileNav />
    </div>
  );
}
