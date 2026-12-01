"use client";

import React from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";

export function MobileNav() {
  const pathname = usePathname();

  const isHome = pathname === "/" || pathname === "/dashboard";
  const isTrips = pathname === "/trips" || pathname.startsWith("/trips") && !pathname.includes("expenses") && !pathname.includes("itinerary") && !pathname.includes("settlement");
  const isWallet = pathname === "/wallet" || pathname.includes("expenses") || pathname.includes("settlement");
  const isPlanner = pathname === "/planner" || pathname.includes("itinerary");
  const isProfile = pathname === "/profile" || pathname === "/settings";

  return (
    <nav className="fixed bottom-0 left-0 right-0 max-w-[430px] mx-auto z-50 pb-safe bg-[#09090b]/90 backdrop-blur-xl border-t border-zinc-800/80 shadow-[0_-4px_24px_rgba(0,0,0,0.7)]">
      <div className="flex items-center justify-around h-16 px-2">
        {/* Home */}
        <Link
          href="/"
          className={`flex flex-col items-center justify-center min-w-[56px] min-h-[44px] py-1 relative transition-colors ${
            isHome ? "text-violet-400 font-semibold" : "text-zinc-400 hover:text-violet-300"
          }`}
        >
          <span className="material-symbols-outlined text-[23px]">home</span>
          <span className="text-[11px] tracking-tight">Home</span>
          {isHome && (
            <span className="absolute -bottom-0.5 w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
          )}
        </Link>

        {/* Trips */}
        <Link
          href="/trips"
          className={`flex flex-col items-center justify-center min-w-[56px] min-h-[44px] py-1 relative transition-colors ${
            isTrips ? "text-violet-400 font-semibold" : "text-zinc-400 hover:text-violet-300"
          }`}
        >
          <span className="material-symbols-outlined text-[23px]">explore</span>
          <span className="text-[11px] tracking-tight">Trips</span>
          {isTrips && (
            <span className="absolute -bottom-0.5 w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
          )}
        </Link>

        {/* Wallet */}
        <Link
          href="/wallet"
          className={`flex flex-col items-center justify-center min-w-[56px] min-h-[44px] py-1 relative transition-colors ${
            isWallet ? "text-violet-400 font-semibold" : "text-zinc-400 hover:text-violet-300"
          }`}
        >
          <span className="material-symbols-outlined text-[23px]">account_balance_wallet</span>
          <span className="text-[11px] tracking-tight">Wallet</span>
          {isWallet && (
            <span className="absolute -bottom-0.5 w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
          )}
        </Link>

        {/* Planner */}
        <Link
          href="/planner"
          className={`flex flex-col items-center justify-center min-w-[56px] min-h-[44px] py-1 relative transition-colors ${
            isPlanner ? "text-violet-400 font-semibold" : "text-zinc-400 hover:text-violet-300"
          }`}
        >
          <span className="material-symbols-outlined text-[23px]">calendar_month</span>
          <span className="text-[11px] tracking-tight">Planner</span>
          {isPlanner && (
            <span className="absolute -bottom-0.5 w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
          )}
        </Link>

        {/* Profile */}
        <Link
          href="/profile"
          className={`flex flex-col items-center justify-center min-w-[56px] min-h-[44px] py-1 relative transition-colors ${
            isProfile ? "text-violet-400 font-semibold" : "text-zinc-400 hover:text-violet-300"
          }`}
        >
          <span className="material-symbols-outlined text-[23px]">person</span>
          <span className="text-[11px] tracking-tight">Profile</span>
          {isProfile && (
            <span className="absolute -bottom-0.5 w-1.5 h-1.5 rounded-full bg-violet-400 shadow-[0_0_8px_#a78bfa]" />
          )}
        </Link>
      </div>
    </nav>
  );
}
