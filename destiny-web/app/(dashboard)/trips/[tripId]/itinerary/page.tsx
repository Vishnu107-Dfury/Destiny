"use client";

import { useState } from "react";
import Link from "next/link";
import { Sparkles, Plus, ArrowLeft } from "lucide-react";

interface Activity {
  id: string;
  day: number;
  time: string;
  title: string;
  desc: string;
  cost: number;
  category: string;
}

const initialItinerary: Activity[] = [
  { id: "1", day: 1, time: "06:00 AM", title: "Early Departure from Bangalore", desc: "Start via Mysore Expressway to beat morning highway traffic.", cost: 1200, category: "Transport" },
  { id: "2", day: 1, time: "01:30 PM", title: "Hillside Cottage Check-in", desc: "Freshen up and unpack luggage.", cost: 0, category: "Hotel" },
  { id: "3", day: 1, time: "04:30 PM", title: "Sunset Boating at Ooty Lake", desc: "Pedal boats surrounded by eucalyptus groves.", cost: 450, category: "Sightseeing" },
  { id: "4", day: 2, time: "09:00 AM", title: "Botanical Garden Walk", desc: "Terraced flora beds and 20M-year-old fossilized tree trunk.", cost: 360, category: "Sightseeing" },
  { id: "5", day: 2, time: "02:00 PM", title: "Doddabetta Peak Viewpoint", desc: "Highest summit in the Nilgiris with panoramic telescope house.", cost: 200, category: "Sightseeing" },
  { id: "6", day: 2, time: "05:30 PM", title: "Artisanal Chocolate & Tea Factory", desc: "Fresh homemade chocolate sampling and warm orthodox Nilgiri tea.", cost: 600, category: "Food" },
  { id: "7", day: 3, time: "10:00 AM", title: "Pykara Waterfalls & Speedboating", desc: "Cascading forest streams amidst Shola vegetation reserves.", cost: 800, category: "Sightseeing" },
];

export default function ItineraryPage() {
  const [selectedDay, setSelectedDay] = useState(1);
  const [activities, setActivities] = useState<Activity[]>(initialItinerary);
  const [showAddModal, setShowAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState("");
  const [newTime, setNewTime] = useState("10:00 AM");
  const [newCost, setNewCost] = useState("0");
  const [newDesc, setNewDesc] = useState("");

  const filtered = activities.filter((a) => a.day === selectedDay);

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newTitle) return;
    const item: Activity = {
      id: String(Date.now()),
      day: selectedDay,
      time: newTime,
      title: newTitle,
      desc: newDesc,
      cost: parseFloat(newCost) || 0,
      category: "Activity",
    };
    setActivities([...activities, item]);
    setShowAddModal(false);
    setNewTitle("");
    setNewDesc("");
  };

  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] pb-20">
      <header className="border-b border-zinc-800/70 bg-[#09090b]/85 backdrop-blur-xl sticky top-0 z-40">
        <div className="px-4 h-16 flex items-center justify-between gap-2">
          <div className="flex items-center gap-3">
            <Link
              href="/dashboard"
              className="w-9 h-9 flex items-center justify-center text-zinc-400 hover:text-white rounded-xl bg-[#121217] border border-zinc-800 transition"
            >
              <ArrowLeft className="w-4 h-4" />
            </Link>
            <div>
              <h1 className="font-bold text-base text-white leading-tight">
                AI Itinerary Studio
              </h1>
              <p className="text-[11px] text-zinc-400">Ooty Road Trip 2026 • 4 Days</p>
            </div>
          </div>
          <button
            onClick={() => setShowAddModal(true)}
            className="flex items-center gap-1.5 px-3 py-1.5 bg-[#a78bfa] text-[#0a0012] font-bold text-xs rounded-xl hover:bg-[#c4b5fd] transition"
          >
            <Plus className="w-3.5 h-3.5" /> Add
          </button>
        </div>
      </header>

      <main className="px-4 py-6 space-y-5">
        <div className="grid grid-cols-4 gap-1.5 p-1 bg-[#121217] border border-zinc-800 rounded-xl">
          {[1, 2, 3, 4].map((d) => (
            <button
              key={d}
              onClick={() => setSelectedDay(d)}
              className={`py-2 text-xs font-bold rounded-lg transition ${
                selectedDay === d
                  ? "bg-[#a78bfa]/20 text-[#ede9fe] border border-[#a78bfa]/50"
                  : "text-zinc-400 hover:text-zinc-200 border border-transparent"
              }`}
            >
              Day {d}
            </button>
          ))}
        </div>

        <div className="p-3.5 bg-violet-500/10 border border-violet-500/25 rounded-xl flex items-center gap-3">
          <Sparkles className="w-4 h-4 text-[#a78bfa] flex-shrink-0" />
          <p className="text-xs text-[#c4b5fd]">
            Auto-optimized for driving buffers, weather forecasts, and estimated group spend.
          </p>
        </div>

        <div className="space-y-3">
          {filtered.length === 0 ? (
            <div className="text-center py-10 obsidian-card rounded-2xl border border-zinc-800">
              <p className="text-zinc-400 text-xs mb-3">
                No plans added for Day {selectedDay}
              </p>
              <button
                onClick={() => setShowAddModal(true)}
                className="px-4 py-2 bg-[#a78bfa] text-[#0a0012] text-xs font-bold rounded-xl"
              >
                Add Activity
              </button>
            </div>
          ) : (
            filtered.map((item) => (
              <div
                key={item.id}
                className="p-4 obsidian-card rounded-2xl border border-zinc-800/80 space-y-2"
              >
                <div className="flex items-center gap-2">
                  <span className="text-[11px] font-bold font-mono text-[#c4b5fd] bg-violet-500/15 border border-violet-500/25 px-2 py-0.5 rounded-md">
                    {item.time}
                  </span>
                  <span className="text-[11px] font-medium text-zinc-400 bg-[#18181f] border border-zinc-800 px-2 py-0.5 rounded-md">
                    {item.category}
                  </span>
                </div>
                <h3 className="text-sm font-bold text-white">{item.title}</h3>
                {item.desc && <p className="text-zinc-400 text-xs">{item.desc}</p>}
                {item.cost > 0 && (
                  <p className="text-xs font-semibold text-[#34d399] font-mono">
                    Est. Cost: ₹{item.cost}
                  </p>
                )}
              </div>
            ))
          )}
        </div>
      </main>

      {showAddModal && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-md z-50 flex items-center justify-center p-4">
          <div className="bg-[#121217] rounded-2xl p-5 max-w-sm w-full border border-violet-500/30 shadow-2xl">
            <h3 className="text-base font-bold text-white mb-4">
              Add Activity for Day {selectedDay}
            </h3>
            <form onSubmit={handleAdd} className="space-y-3.5">
              <div>
                <label className="block text-[11px] font-semibold uppercase tracking-wider text-zinc-400 mb-1">
                  Time
                </label>
                <input
                  type="text"
                  value={newTime}
                  onChange={(e) => setNewTime(e.target.value)}
                  className="w-full px-3 py-2 bg-[#09090b] border border-zinc-800 rounded-xl text-sm text-white focus:outline-none focus:ring-2 focus:ring-[#a78bfa]"
                  placeholder="10:00 AM"
                />
              </div>
              <div>
                <label className="block text-[11px] font-semibold uppercase tracking-wider text-zinc-400 mb-1">
                  Activity Title
                </label>
                <input
                  type="text"
                  required
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  className="w-full px-3 py-2 bg-[#09090b] border border-zinc-800 rounded-xl text-sm text-white focus:outline-none focus:ring-2 focus:ring-[#a78bfa]"
                  placeholder="Visit Tea Museum"
                />
              </div>
              <div>
                <label className="block text-[11px] font-semibold uppercase tracking-wider text-zinc-400 mb-1">
                  Notes / Description
                </label>
                <input
                  type="text"
                  value={newDesc}
                  onChange={(e) => setNewDesc(e.target.value)}
                  className="w-full px-3 py-2 bg-[#09090b] border border-zinc-800 rounded-xl text-sm text-white focus:outline-none focus:ring-2 focus:ring-[#a78bfa]"
                  placeholder="Ticket counters close at 5 PM"
                />
              </div>
              <div>
                <label className="block text-[11px] font-semibold uppercase tracking-wider text-zinc-400 mb-1">
                  Est. Cost (₹)
                </label>
                <input
                  type="number"
                  value={newCost}
                  onChange={(e) => setNewCost(e.target.value)}
                  className="w-full px-3 py-2 bg-[#09090b] border border-zinc-800 rounded-xl text-sm text-white focus:outline-none focus:ring-2 focus:ring-[#a78bfa]"
                  placeholder="500"
                />
              </div>
              <div className="flex gap-2.5 pt-2">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="flex-1 py-2 text-xs font-semibold text-zinc-400 bg-[#18181f] border border-zinc-800 hover:text-white rounded-xl transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="flex-1 py-2 text-xs font-bold text-[#0a0012] bg-[#a78bfa] hover:bg-[#c4b5fd] rounded-xl transition"
                >
                  Add Activity
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
