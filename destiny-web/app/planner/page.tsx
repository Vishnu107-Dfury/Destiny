"use client";

import React, { useState } from "react";
import Link from "next/link";
import { MobileNav } from "@/components/MobileNav";

interface DayOption {
  dayNum: number;
  weekday: string;
  label: string;
  isToday?: boolean;
}

const DAYS: DayOption[] = [
  { dayNum: 14, weekday: "Mon", label: "Day 1" },
  { dayNum: 15, weekday: "Tue", label: "Day 2" },
  { dayNum: 16, weekday: "Wed", label: "Day 3", isToday: true },
  { dayNum: 17, weekday: "Thu", label: "Day 4" },
  { dayNum: 18, weekday: "Fri", label: "Day 5" },
  { dayNum: 19, weekday: "Sat", label: "Day 6" },
  { dayNum: 20, weekday: "Sun", label: "Day 7" },
];

export default function TripPlannerPage() {
  const [selectedDay, setSelectedDay] = useState(16);
  const [finzoIntelDismissed, setFinzoIntelDismissed] = useState(false);
  const [voteCount, setVoteCount] = useState({ gion: 3, kiyomizu: 1 });
  const [hasVoted, setHasVoted] = useState<"gion" | "kiyomizu" | null>(null);
  const [toastMsg, setToastMsg] = useState<string | null>(null);
  const [showAddActivityModal, setShowAddActivityModal] = useState(false);
  const [activityTitle, setActivityTitle] = useState("");
  const [activityTime, setActivityTime] = useState("");

  const triggerToast = (msg: string) => {
    setToastMsg(msg);
    setTimeout(() => setToastMsg(null), 3000);
  };

  const handleVote = (option: "gion" | "kiyomizu") => {
    if (hasVoted === option) return;
    if (option === "gion") {
      setVoteCount({ gion: voteCount.gion + 1, kiyomizu: hasVoted === "kiyomizu" ? voteCount.kiyomizu - 1 : voteCount.kiyomizu });
      setHasVoted("gion");
      triggerToast("Voted for Gion Tea Ceremony!");
    } else {
      setVoteCount({ gion: hasVoted === "gion" ? voteCount.gion - 1 : voteCount.gion, kiyomizu: voteCount.kiyomizu + 1 });
      setHasVoted("kiyomizu");
      triggerToast("Voted for Kiyomizu-dera Sunset!");
    }
  };

  const totalVotes = voteCount.gion + voteCount.kiyomizu;
  const gionPct = Math.round((voteCount.gion / totalVotes) * 100);
  const kiyomizuPct = 100 - gionPct;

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
              <span className="text-sm font-medium tracking-tight text-zinc-400 truncate max-w-[130px]">Planner</span>
            </div>
          </Link>
          <div className="flex items-center gap-2">
            <button
              onClick={() => triggerToast("Itinerary synced with Kyoto meteorological radar.")}
              aria-label="Notifications"
              className="w-11 h-11 flex items-center justify-center rounded-full text-zinc-400 hover:text-white hover:bg-zinc-900 transition-colors"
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

      {/* Toast Alert */}
      {toastMsg && (
        <div className="fixed top-20 left-4 right-4 max-w-[398px] mx-auto z-50 p-3 bg-zinc-900/95 border border-violet-500/50 rounded-xl shadow-2xl backdrop-blur-md flex items-center justify-between animate-in fade-in slide-in-from-top duration-200">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-violet-400 text-lg">check_circle</span>
            <span className="text-xs text-zinc-200 font-medium">{toastMsg}</span>
          </div>
          <button onClick={() => setToastMsg(null)} className="text-zinc-500 hover:text-zinc-300">
            <span className="material-symbols-outlined text-sm">close</span>
          </button>
        </div>
      )}

      {/* Add Activity Modal */}
      {showAddActivityModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-[#121217] border border-violet-500/40 rounded-2xl max-w-sm w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between">
              <h3 className="font-bold text-white text-base flex items-center gap-2">
                <span className="material-symbols-outlined text-violet-400">add</span>
                Add Day {selectedDay - 13} Activity
              </h3>
              <button onClick={() => setShowAddActivityModal(false)} className="text-zinc-400 hover:text-white">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>
            <div className="space-y-3">
              <div>
                <label className="text-xs text-zinc-400 block mb-1">Activity Name</label>
                <input
                  type="text"
                  placeholder="e.g. Fushimi Inari Torii Gates Trek"
                  value={activityTitle}
                  onChange={(e) => setActivityTitle(e.target.value)}
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-3.5 py-2.5 text-xs text-white focus:outline-none focus:border-violet-400"
                />
              </div>
              <div>
                <label className="text-xs text-zinc-400 block mb-1">Scheduled Time</label>
                <input
                  type="text"
                  placeholder="e.g. 04:30 PM - 06:00 PM"
                  value={activityTime}
                  onChange={(e) => setActivityTime(e.target.value)}
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-3.5 py-2.5 text-xs text-white focus:outline-none focus:border-violet-400"
                />
              </div>
            </div>
            <div className="flex gap-2 pt-1">
              <button
                onClick={() => setShowAddActivityModal(false)}
                className="flex-1 py-2.5 rounded-xl bg-zinc-800 text-zinc-300 text-xs font-semibold hover:bg-zinc-700"
              >
                Cancel
              </button>
              <button
                onClick={() => {
                  setShowAddActivityModal(false);
                  triggerToast(`Added "${activityTitle || "Activity"}" to Day ${selectedDay - 13} schedule!`);
                  setActivityTitle("");
                  setActivityTime("");
                }}
                className="flex-1 py-2.5 rounded-xl bg-violet-600 hover:bg-violet-500 text-white text-xs font-semibold shadow-lg shadow-violet-950/40"
              >
                Add Stop
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Main Content */}
      <main className="flex flex-col relative w-full pt-16 pb-24 bg-[#09090b] min-h-screen">
        <div className="flex flex-col w-full text-white">
          {/* Sub-header & Trip Metadata Banner */}
          <div className="px-5 pt-3 pb-4 flex flex-col gap-2">
            <div className="flex items-center justify-between">
              <span className="text-[11px] font-semibold tracking-wider uppercase text-violet-400 flex items-center gap-1.5">
                <span className="w-1.5 h-1.5 rounded-full bg-violet-400 animate-pulse" />
                Kyoto Expedition
              </span>
              <div className="px-2.5 py-0.5 rounded-full bg-zinc-900 border border-zinc-800 text-[11px] font-medium text-zinc-400 flex items-center gap-1 shadow-sm">
                <span className="material-symbols-outlined text-[13px] text-violet-400">calendar_today</span>
                Oct 14 – 21, 2024
              </div>
            </div>
            <div className="flex items-baseline justify-between">
              <h1 className="text-xl font-semibold tracking-tight text-white">Calendar &amp; Itinerary</h1>
              <span className="text-xs text-zinc-400">Autumn Solstice Run</span>
            </div>
          </div>

          {/* 7-Day Horizontal Date Carousel */}
          <div className="w-full overflow-x-auto no-scrollbar px-5 pb-3">
            <div className="flex items-center gap-2.5 min-w-max" id="date-strip">
              {DAYS.map((d) => {
                const isActive = selectedDay === d.dayNum;
                return (
                  <button
                    key={d.dayNum}
                    onClick={() => {
                      setSelectedDay(d.dayNum);
                      triggerToast(`Switched view to Day ${d.dayNum - 13} (${d.weekday} ${d.dayNum})`);
                    }}
                    className={`relative flex flex-col items-center justify-center transition-all ${
                      isActive
                        ? "w-16 py-2.5 rounded-xl bg-violet-400 text-[#0a0012] shadow-lg shadow-violet-500/20 scale-105"
                        : "w-14 py-2.5 rounded-xl bg-[#121217] border border-zinc-800/80 text-zinc-400 hover:text-zinc-200 active:scale-95"
                    }`}
                  >
                    {d.isToday && (
                      <div className="absolute -top-1.5 bg-violet-700 text-violet-100 text-[8px] font-bold px-1.5 py-0.2 rounded-full uppercase tracking-wider">
                        Today
                      </div>
                    )}
                    <span className="text-[11px] font-bold uppercase">{d.weekday}</span>
                    <span className={`leading-tight mt-0.5 ${isActive ? "text-lg font-bold" : "text-base font-semibold text-white"}`}>
                      {d.dayNum}
                    </span>
                    <span className={`text-[9px] mt-0.5 ${isActive ? "font-semibold opacity-90" : "text-zinc-500"}`}>
                      {d.label}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          <div className="px-5 flex flex-col gap-4 mt-2">
            {/* Finzo Route Intelligence Card */}
            {!finzoIntelDismissed && (
              <div className="relative overflow-hidden rounded-2xl bg-[#18181f] border border-violet-500/25 p-4 flex gap-3.5 items-center shadow-md">
                <div className="absolute -right-6 -bottom-6 w-28 h-28 bg-violet-500/10 rounded-full blur-2xl pointer-events-none" />
                {/* FINZO Pink Flamingo Mascot */}
                <div className="relative flex-shrink-0 w-20 h-20 flex items-center justify-center">
                  <img
                    alt="Finzo Mascot"
                    className="w-full h-full object-contain drop-shadow-[0_4px_12px_rgba(167,139,250,0.35)] animate-finzo-float"
                    src="/brand/finzo-flamingo.png"
                  />
                  <span className="absolute bottom-0 right-1 w-2.5 h-2.5 rounded-full bg-emerald-400 ring-2 ring-black" />
                </div>
                {/* Intel Message Content */}
                <div className="flex flex-col min-w-0 pr-1">
                  <div className="flex flex-col gap-1 mb-1">
                    <div className="flex items-center justify-between gap-1">
                      <div className="flex items-center gap-1.5">
                        <span className="text-xs font-semibold text-violet-300 tracking-tight">Finzo Itinerary Intel</span>
                        <span className="material-symbols-outlined text-xs text-violet-400">auto_awesome</span>
                      </div>
                    </div>
                    <span className="text-[9px] font-semibold px-2 py-0.5 rounded-full bg-violet-500/20 text-violet-300 flex items-center gap-1 border border-violet-500/20 self-start">
                      🌧️ Rain Alert • Hydro-Shield Active
                    </span>
                  </div>
                  <p className="text-[12px] text-zinc-300 leading-relaxed line-clamp-3">
                    Rain expected tomorrow afternoon in Uji. Suggest swapping Fushimi Inari morning hike with Kyoto Museum!
                  </p>
                  <div className="flex items-center gap-2 mt-2">
                    <button
                      onClick={() => {
                        setFinzoIntelDismissed(true);
                        triggerToast("Applied swap! Schedule updated to indoor Kyoto Museum during rain.");
                      }}
                      className="px-2.5 py-1 rounded-lg bg-violet-700 text-violet-100 text-[11px] font-medium hover:bg-violet-600 transition-colors flex items-center gap-1"
                    >
                      <span>Apply Swap</span>
                      <span className="material-symbols-outlined text-[13px]">swap_horiz</span>
                    </button>
                    <button
                      onClick={() => setFinzoIntelDismissed(true)}
                      className="px-2 py-1 rounded-lg bg-zinc-800 text-zinc-400 text-[11px] hover:text-zinc-200 transition-colors"
                    >
                      Dismiss
                    </button>
                  </div>
                </div>
              </div>
            )}

            {/* Group Consensus & Activity Voting Banner */}
            <div className="rounded-xl bg-[#121217] border border-zinc-800/80 p-3.5 flex flex-col gap-2.5 shadow-sm">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="w-6 h-6 rounded-lg bg-zinc-800 flex items-center justify-center text-violet-400">
                    <span className="material-symbols-outlined text-sm">how_to_vote</span>
                  </span>
                  <span className="text-xs font-semibold text-white">Tomorrow&apos;s Activity Vote</span>
                </div>
                <span className="text-[10px] text-zinc-400 bg-zinc-900 border border-zinc-800 px-2 py-0.5 rounded-full">
                  2 hrs left
                </span>
              </div>
              {/* Voting Options Bars */}
              <div className="flex flex-col gap-2 pt-1">
                {/* Option 1 */}
                <button
                  onClick={() => handleVote("gion")}
                  className="flex flex-col gap-1 text-left group transition"
                >
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-medium text-white flex items-center gap-1.5 group-hover:text-violet-300">
                      <span className="w-2 h-2 rounded-full bg-violet-400" />
                      Gion Tea Ceremony {hasVoted === "gion" && "✓ (Your vote)"}
                    </span>
                    <span className="text-violet-400 font-semibold">{voteCount.gion} votes ({gionPct}%)</span>
                  </div>
                  <div className="w-full h-1.5 bg-zinc-800 rounded-full overflow-hidden">
                    <div
                      className="bg-violet-400 h-full rounded-full transition-all duration-500"
                      style={{ width: `${gionPct}%` }}
                    />
                  </div>
                </button>

                {/* Option 2 */}
                <button
                  onClick={() => handleVote("kiyomizu")}
                  className="flex flex-col gap-1 text-left group transition"
                >
                  <div className="flex items-center justify-between text-xs">
                    <span className="text-zinc-300 flex items-center gap-1.5 group-hover:text-violet-300">
                      <span className="w-2 h-2 rounded-full bg-zinc-500" />
                      Kiyomizu-dera Sunset {hasVoted === "kiyomizu" && "✓ (Your vote)"}
                    </span>
                    <span className="text-zinc-400 font-medium">{voteCount.kiyomizu} vote ({kiyomizuPct}%)</span>
                  </div>
                  <div className="w-full h-1.5 bg-zinc-800 rounded-full overflow-hidden">
                    <div
                      className="bg-zinc-500 h-full rounded-full transition-all duration-500"
                      style={{ width: `${kiyomizuPct}%` }}
                    />
                  </div>
                </button>
              </div>
            </div>

            {/* Day Schedule Timeline Header */}
            <div className="flex items-center justify-between pt-2">
              <div className="flex items-center gap-2">
                <span className="text-sm font-semibold tracking-tight text-white">Day {selectedDay - 13} Schedule</span>
                <span className="px-2 py-0.5 rounded bg-zinc-900 border border-zinc-800 text-zinc-400 text-[10px]">
                  5 Activities
                </span>
              </div>
              <button
                onClick={() => triggerToast("Filtered schedule by transport proximity.")}
                className="text-xs text-violet-400 font-medium flex items-center gap-0.5 hover:underline"
              >
                <span className="material-symbols-outlined text-sm">filter_list</span>
                Filter
              </button>
            </div>

            {/* Chronological Timeline List */}
            <div className="relative flex flex-col gap-3 pb-8">
              {/* Event 1: Completed */}
              <div className="relative flex items-start gap-3 pl-1">
                <div className="flex flex-col items-center w-14 pt-0.5 flex-shrink-0">
                  <span className="text-[11px] font-medium text-zinc-400">09:00 AM</span>
                  <span className="text-[9px] text-zinc-500">10:30 AM</span>
                  <div className="w-0.5 flex-1 bg-zinc-800 my-1" />
                </div>
                <div className="flex-1 rounded-xl bg-[#121217] border border-zinc-800/80 p-3.5 flex flex-col gap-1.5 opacity-75">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="text-xs font-semibold text-white line-clamp-1">Arashiyama Bamboo Grove Walk</h2>
                    <span className="px-2 py-0.5 rounded-full bg-emerald-950/60 border border-emerald-500/40 text-emerald-300 text-[10px] font-medium flex items-center gap-1 flex-shrink-0">
                      <span className="material-symbols-outlined text-[11px]">check_circle</span>
                      Done
                    </span>
                  </div>
                  <p className="text-[11px] text-zinc-400 line-clamp-1">Scenic morning walking route via north gate path.</p>
                  <div className="flex items-center gap-3 text-[10px] text-zinc-500 mt-0.5">
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">pin_drop</span>Sagano, Kyoto
                    </span>
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">directions_walk</span>1.8 km
                    </span>
                  </div>
                </div>
              </div>

              {/* Event 2: CURRENT / ACTIVE EVENT */}
              <div className="relative flex items-start gap-3 pl-1">
                <div className="flex flex-col items-center w-14 pt-0.5 flex-shrink-0">
                  <span className="text-[11px] font-bold text-violet-400">11:00 AM</span>
                  <span className="text-[9px] text-violet-300/80">01:00 PM</span>
                  <div className="w-0.5 flex-1 bg-violet-500/40 my-1" />
                </div>
                <div className="relative flex-1 rounded-xl bg-[#18181f] border border-violet-500/40 p-4 flex flex-col gap-2 shadow-lg shadow-violet-950/40">
                  <div className="absolute -left-1.5 top-5 w-3 h-3 rounded-full bg-violet-400 ring-4 ring-[#09090b] shadow-[0_0_10px_#a78bfa]" />
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-1.5">
                      <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
                      <span className="text-[10px] font-bold uppercase tracking-wider text-violet-300">Happening Now</span>
                    </div>
                    <span className="px-2 py-0.5 rounded bg-violet-400 text-[#0a0012] text-[10px] font-semibold flex items-center gap-1">
                      <span className="material-symbols-outlined text-[11px]">confirmation_number</span>
                      Group passes attached
                    </span>
                  </div>
                  <h2 className="text-sm font-semibold text-white leading-tight">Tenryu-ji Temple &amp; Zen Gardens</h2>
                  <p className="text-xs text-zinc-300 leading-relaxed">
                    World Heritage Sogenchi Pond strolling tour. Meet near the Hojo veranda for group photo.
                  </p>
                  <div className="flex flex-wrap items-center gap-2 pt-1 border-t-0">
                    <div className="flex items-center gap-1 text-[11px] text-zinc-300 bg-zinc-900 border border-zinc-800 px-2 py-1 rounded">
                      <span className="material-symbols-outlined text-xs text-violet-400">groups</span>
                      4 Travelers
                    </div>
                    <div className="flex items-center gap-1 text-[11px] text-zinc-300 bg-zinc-900 border border-zinc-800 px-2 py-1 rounded">
                      <span className="material-symbols-outlined text-xs text-emerald-400">cloud_queue</span>
                      21°C • Clear
                    </div>
                    <Link
                      className="ml-auto text-[11px] font-medium text-violet-400 hover:underline flex items-center gap-0.5"
                      href="/navigation"
                    >
                      <span>Navigate</span>
                      <span className="material-symbols-outlined text-xs">arrow_forward</span>
                    </Link>
                  </div>
                </div>
              </div>

              {/* Event 3: Upcoming (Food reservation) */}
              <div className="relative flex items-start gap-3 pl-1">
                <div className="flex flex-col items-center w-14 pt-0.5 flex-shrink-0">
                  <span className="text-[11px] font-medium text-white">01:15 PM</span>
                  <span className="text-[9px] text-zinc-400">02:45 PM</span>
                  <div className="w-0.5 flex-1 bg-zinc-800 my-1" />
                </div>
                <div className="flex-1 rounded-xl bg-[#121217] border border-zinc-800/80 p-3.5 flex flex-col gap-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="text-xs font-semibold text-white">Nishiki Market Gourmet Food Tour</h2>
                    <span className="px-2 py-0.5 rounded-full bg-zinc-800 text-zinc-300 text-[10px] font-medium flex items-center gap-1">
                      <span className="material-symbols-outlined text-[11px]">restaurant</span>
                      Reserved (4p)
                    </span>
                  </div>
                  <p className="text-[11px] text-zinc-400 line-clamp-1">Tasting skewers, fresh matcha warabimochi &amp; dashi tamago.</p>
                  <div className="flex items-center justify-between text-[10px] text-zinc-500 mt-0.5">
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">location_on</span>Nakagyo Ward
                    </span>
                    <span className="text-violet-400 font-medium">Table Confirmed #K-88</span>
                  </div>
                </div>
              </div>

              {/* Event 4: Sagano Scenic Train */}
              <div className="relative flex items-start gap-3 pl-1">
                <div className="flex flex-col items-center w-14 pt-0.5 flex-shrink-0">
                  <span className="text-[11px] font-medium text-white">03:30 PM</span>
                  <span className="text-[9px] text-zinc-400">05:00 PM</span>
                  <div className="w-0.5 flex-1 bg-zinc-800 my-1" />
                </div>
                <div className="flex-1 rounded-xl bg-[#121217] border border-zinc-800/80 p-3.5 flex flex-col gap-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="text-xs font-semibold text-white">Sagano Romantic Train &amp; Hozugawa River</h2>
                    <span className="px-2 py-0.5 rounded-full bg-zinc-900 border border-zinc-800 text-zinc-400 text-[10px] font-medium">
                      Scenic
                    </span>
                  </div>
                  <p className="text-[11px] text-zinc-400 line-clamp-1">Open-air carriage car #5 (The Rich car) along the gorge.</p>
                  <div className="flex items-center gap-3 text-[10px] text-zinc-500 mt-0.5">
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">train</span>Torokko Saga
                    </span>
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">photo_camera</span>Golden Hour
                    </span>
                  </div>
                </div>
              </div>

              {/* Event 5: Kaiseki Dinner */}
              <div className="relative flex items-start gap-3 pl-1">
                <div className="flex flex-col items-center w-14 pt-0.5 flex-shrink-0">
                  <span className="text-[11px] font-medium text-white">07:00 PM</span>
                  <span className="text-[9px] text-zinc-400">09:00 PM</span>
                </div>
                <div className="flex-1 rounded-xl bg-[#121217] border border-zinc-800/80 p-3.5 flex flex-col gap-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="text-xs font-semibold text-white">Gion Evening Kaiseki Dinner</h2>
                    <span className="px-2 py-0.5 rounded-full bg-violet-700/60 border border-violet-500/30 text-violet-200 text-[10px] font-medium">
                      Curated
                    </span>
                  </div>
                  <p className="text-[11px] text-zinc-400 line-clamp-1">Traditional 9-course seasonal autumn banquet at Gion Nanba.</p>
                  <div className="flex items-center justify-between text-[10px] text-zinc-500 mt-0.5">
                    <span className="flex items-center gap-1">
                      <span className="material-symbols-outlined text-[13px]">dinner_dining</span>Smart Casual
                    </span>
                    <span className="text-emerald-400 flex items-center gap-0.5">
                      <span className="material-symbols-outlined text-[11px]">verified</span>Prepaid
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Quick Action Sticky Floating Island */}
          <div className="sticky bottom-20 z-30 px-5 mt-auto flex items-center justify-center">
            <div className="flex items-center gap-2 p-1.5 bg-[#1e1e26]/95 border border-zinc-700/60 backdrop-blur-md rounded-full shadow-2xl shadow-black/80">
              <button
                onClick={() => setShowAddActivityModal(true)}
                className="flex items-center gap-1.5 px-4 py-2 rounded-full bg-violet-400 text-[#0a0012] font-semibold text-xs hover:bg-violet-300 transition-all shadow-md active:scale-95"
              >
                <span className="material-symbols-outlined text-base">add</span>
                Add Activity
              </button>
              <button
                onClick={() => triggerToast("Finzo Route Optimizer: 24 mins walking time saved by reordering Sagano stops!")}
                className="flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-zinc-800 text-white text-xs font-medium hover:bg-zinc-700 transition-colors active:scale-95"
              >
                <span className="material-symbols-outlined text-base text-violet-400">route</span>
                Optimize Route
              </button>
              <button
                onClick={() => triggerToast("Share link copied to clipboard: https://destiny.app/exp/kyoto-d3")}
                aria-label="More options"
                className="w-8 h-8 rounded-full bg-zinc-800 text-zinc-300 flex items-center justify-center hover:text-white transition-colors"
              >
                <span className="material-symbols-outlined text-base">share</span>
              </button>
            </div>
          </div>
        </div>
      </main>

      {/* Bottom Navigation */}
      <MobileNav />
    </div>
  );
}
