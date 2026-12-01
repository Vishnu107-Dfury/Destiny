import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: "class",
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        // Stitch Obsidian Violet Tokens
        background: "#09090b",
        surface: {
          DEFAULT: "#0c0c0f",
          dim: "#0c0c0f",
          container: {
            lowest: "#09090b",
            low: "#0f0f12",
            DEFAULT: "#121217",
            high: "#18181f",
            highest: "#1e1e26",
          },
        },
        primary: {
          DEFAULT: "#a78bfa",
          container: "#7c3aed",
          fixed: "#ede9fe",
          dim: "#c4b5fd",
          foreground: "#0a0012",
        },
        secondary: {
          DEFAULT: "#71717a",
          container: "#27272a",
        },
        tertiary: {
          DEFAULT: "#34d399",
          container: "#065f46",
          foreground: "#bbf7d0",
        },
        outline: {
          DEFAULT: "#3f3f46",
          variant: "#27272a",
        },
        destiny: {
          primary: {
            DEFAULT: "#a78bfa",
            light: "#c4b5fd",
            container: "#7c3aed",
          },
          secondary: {
            DEFAULT: "#34d399",
            light: "#6ee7b7",
            container: "#065f46",
          },
          finzo: {
            gold: "#F59E0B",
            goldLight: "#FBBF24",
            goldContainer: "#FEF3C7",
          },
        },
      },
      fontFamily: {
        sans: ["Geist", "Inter", "system-ui", "sans-serif"],
        headline: ["Geist", "sans-serif"],
        body: ["Geist", "sans-serif"],
      },
    },
  },
  plugins: [],
};

export default config;
