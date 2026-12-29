import type { Metadata } from "next";
import "./globals.css";
import { AppShellWrapper } from "@/components/AppShellWrapper";

export const metadata: Metadata = {
  title: "DESTINY — Smart India Travel Companion",
  description: "Plan, finance, navigate, and experience group journeys together with DESTINY and FINZO.",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en">
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover" />
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="" />
        <link
          href="https://fonts.googleapis.com/css2?family=Outfit:wght@600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200&display=swap"
          rel="stylesheet"
        />
      </head>
      <body className="antialiased min-h-screen">
        <AppShellWrapper>{children}</AppShellWrapper>
      </body>
    </html>
  );
}
