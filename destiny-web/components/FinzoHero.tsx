import React from "react";
import Image from "next/image";

interface FinzoHeroProps {
  size?: number;
  mood?: "normal" | "excited" | "celebrating" | "curious" | "sunny" | "rainy" | "focused";
  className?: string;
}

export const FinzoHero: React.FC<FinzoHeroProps> = ({
  size = 280,
  mood = "excited",
  className = "",
}) => {
  return (
    <div
      className={`relative flex items-center justify-center animate-finzo-float ${className}`}
      style={{ width: size, height: size }}
    >
      {/* Radiant Violet / Emerald Ambient Aura */}
      <div
        className="absolute inset-0 rounded-full blur-3xl opacity-60 pointer-events-none"
        style={{
          background: "radial-gradient(circle, rgba(167, 139, 250, 0.35) 0%, rgba(52, 211, 153, 0.15) 50%, transparent 70%)"
        }}
      />

      {/* Render 3D Mascot from Stitch Asset */}
      <img
        src="/stitch/finzo_3d.png"
        alt="FINZO - Mascot of Destiny"
        width={size}
        height={size}
        className="relative object-contain drop-shadow-[0_12px_24px_rgba(124,58,237,0.35)] select-none"
      />
    </div>
  );
};
