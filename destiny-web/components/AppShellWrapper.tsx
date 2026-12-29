"use client";

import React from "react";
import { usePathname } from "next/navigation";
import { FinzoFloatingWidget } from "@/components/FinzoFloatingWidget";

const LEGAL_ROUTES = new Set(["/privacy", "/privacy-policy", "/terms"]);

export function AppShellWrapper({ children }: { children: React.ReactNode }) {
  const pathname = usePathname() || "";
  const isLegalRoute = LEGAL_ROUTES.has(pathname);

  if (isLegalRoute) {
    return <div className="min-h-screen w-full">{children}</div>;
  }

  return (
    <div className="bg-[#050507] text-[#fafafa] min-h-screen flex justify-center">
      <div className="w-full max-w-[430px] min-h-screen bg-[#09090b] text-[#fafafa] relative shadow-[0_0_80px_rgba(0,0,0,0.9)] border-x border-zinc-800/40 flex flex-col overflow-x-hidden">
        {children}
        <FinzoFloatingWidget />
      </div>
    </div>
  );
}
