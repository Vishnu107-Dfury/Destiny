import type { Metadata } from "next";
import "./globals.css";
import { FinzoFloatingWidget } from "@/components/FinzoFloatingWidget";

export const metadata: Metadata = {
  title: "Destiny — AI-Powered Group Travel Companion",
  description: "Plan, finance, navigate, and experience group journeys together with Destiny and FINZO.",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html className="dark" lang="en">
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover" />
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="" />
        <link
          href="https://fonts.googleapis.com/css2?family=Geist:wght@300;400;500;600;700;800&family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200&display=swap"
          rel="stylesheet"
        />
      </head>
      <body className="bg-[#050507] text-[#fafafa] antialiased min-h-screen flex justify-center">
        {/* Mobile View Container Shell */}
        <div className="w-full max-w-[430px] min-h-screen bg-[#09090b] text-[#fafafa] relative shadow-[0_0_80px_rgba(0,0,0,0.9)] border-x border-zinc-800/40 flex flex-col overflow-x-hidden">
          {children}
          {/* Global Floating FINZO AI Widget */}
          <FinzoFloatingWidget />
        </div>
      </body>
    </html>
  );
}
