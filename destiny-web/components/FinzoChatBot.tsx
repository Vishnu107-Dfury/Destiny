"use client";

import React, { useState, useEffect, useRef } from "react";

interface Message {
  role: "user" | "assistant";
  content: string;
}

export function FinzoChatBot() {
  const [messages, setMessages] = useState<Message[]>([
    {
      role: "assistant",
      content:
        "Hi Elena! I'm **FINZO**, your AI travel companion. Ask me anything about our Kyoto trip, navigating crowds, finding good food, or splitting expenses!",
    },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [showSettings, setShowSettings] = useState(false);
  const [provider, setProvider] = useState<"gemini" | "openai">("gemini");
  const [apiKey, setApiKey] = useState("");
  const [savedKeyNotice, setSavedKeyNotice] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const storedProvider = localStorage.getItem("finzo_ai_provider") as "gemini" | "openai" | null;
    const storedKey = localStorage.getItem("finzo_ai_key");
    if (storedProvider) setProvider(storedProvider);
    if (storedKey) setApiKey(storedKey);
  }, []);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  const handleSaveSettings = () => {
    localStorage.setItem("finzo_ai_provider", provider);
    localStorage.setItem("finzo_ai_key", apiKey.trim());
    setSavedKeyNotice(true);
    setTimeout(() => {
      setSavedKeyNotice(false);
      setShowSettings(false);
    }, 1200);
  };

  const handleClearKey = () => {
    localStorage.removeItem("finzo_ai_key");
    setApiKey("");
  };

  const handleSend = async (userText?: string) => {
    const textToSend = userText || input;
    if (!textToSend.trim() || loading) return;

    const newMessages: Message[] = [...messages, { role: "user", content: textToSend }];
    setMessages(newMessages);
    setInput("");
    setLoading(true);

    try {
      const res = await fetch("/api/finzo-chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          messages: newMessages,
          provider,
          apiKey: apiKey.trim() || undefined,
        }),
      });

      const data = await res.json();
      if (res.ok && data.reply) {
        setMessages((prev) => [...prev, { role: "assistant", content: data.reply }]);
      } else {
        setMessages((prev) => [
          ...prev,
          {
            role: "assistant",
            content: `⚠️ ${data.error || "Unable to reach AI service. Please check your API key."}`,
          },
        ]);
      }
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          content: "⚠️ Connection error. Please check your internet connection.",
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-[#16132b] via-[#121219] to-[#0c0c11] border border-violet-500/35 shadow-[0_8px_32px_rgba(139,92,246,0.18)] p-4 flex flex-col gap-3">
      {/* Glow highlight */}
      <div className="absolute -top-10 -right-10 w-40 h-40 bg-violet-500/15 rounded-full blur-2xl pointer-events-none" />

      {/* Header */}
      <div className="relative z-10 flex items-center justify-between pb-2 border-b border-zinc-800/80">
        <div className="flex items-center gap-3">
          <div className="relative flex-shrink-0">
            <div className="w-11 h-11 rounded-2xl bg-gradient-to-br from-violet-600/30 via-purple-900/40 to-black/60 p-1 border border-violet-400/40 shadow-[0_0_14px_rgba(167,139,250,0.35)] flex items-center justify-center">
              <img
                alt="Finzo Mascot"
                className="w-9 h-9 object-contain animate-finzo-float"
                src="/brand/finzo-flamingo.png"
              />
            </div>
            <span className="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 bg-emerald-400 rounded-full ring-2 ring-[#0c0c11]" />
          </div>
          <div className="flex flex-col">
            <div className="flex items-center gap-1.5">
              <span className="text-xs font-bold text-white tracking-wide">Finzo AI Chatbot</span>
              <span className="text-[10px] font-semibold text-emerald-400 bg-emerald-950/60 border border-emerald-500/30 px-1.5 py-0.2 rounded">
                {apiKey ? (provider === "gemini" ? "Gemini Live" : "ChatGPT Live") : "Active"}
              </span>
            </div>
            <span className="text-[11px] text-zinc-400">Your AI Travel Companion</span>
          </div>
        </div>

        <button
          onClick={() => setShowSettings(!showSettings)}
          className={`px-2.5 py-1.5 rounded-xl border text-[11px] font-medium flex items-center gap-1 transition-all ${
            apiKey
              ? "bg-violet-500/15 border-violet-500/40 text-violet-300"
              : "bg-zinc-900 border-zinc-800 text-zinc-400 hover:text-white"
          }`}
          title="Configure Gemini or ChatGPT API Key"
        >
          <span className="material-symbols-outlined text-[15px]">settings</span>
          <span>API Key</span>
        </button>
      </div>

      {/* Settings Modal / Drawer */}
      {showSettings && (
        <div className="relative z-20 p-3 bg-zinc-950/90 border border-violet-500/30 rounded-xl space-y-2.5 text-xs animate-in fade-in duration-150">
          <div className="flex items-center justify-between">
            <span className="font-semibold text-white flex items-center gap-1.5">
              <span className="material-symbols-outlined text-violet-400 text-sm">key</span>
              Link AI Provider & API Key
            </span>
            <button onClick={() => setShowSettings(false)} className="text-zinc-500 hover:text-white">
              <span className="material-symbols-outlined text-base">close</span>
            </button>
          </div>

          <div className="flex gap-2">
            <button
              onClick={() => setProvider("gemini")}
              className={`flex-1 py-1.5 rounded-lg border text-center transition-all ${
                provider === "gemini"
                  ? "bg-violet-600 border-violet-400 text-white font-semibold"
                  : "bg-zinc-900 border-zinc-800 text-zinc-400 hover:text-white"
              }`}
            >
              Google Gemini
            </button>
            <button
              onClick={() => setProvider("openai")}
              className={`flex-1 py-1.5 rounded-lg border text-center transition-all ${
                provider === "openai"
                  ? "bg-violet-600 border-violet-400 text-white font-semibold"
                  : "bg-zinc-900 border-zinc-800 text-zinc-400 hover:text-white"
              }`}
            >
              ChatGPT (OpenAI)
            </button>
          </div>

          <div>
            <label className="text-[11px] text-zinc-400 block mb-1">
              Enter {provider === "gemini" ? "Google Gemini API Key" : "OpenAI API Key"}
            </label>
            <input
              type="password"
              placeholder={provider === "gemini" ? "AIzaSy..." : "sk-..."}
              value={apiKey}
              onChange={(e) => setApiKey(e.target.value)}
              className="w-full bg-zinc-900 border border-zinc-800 rounded-lg px-3 py-1.5 text-xs text-white font-mono focus:outline-none focus:border-violet-400"
            />
          </div>

          <div className="flex items-center justify-between pt-1">
            {apiKey ? (
              <button onClick={handleClearKey} className="text-[11px] text-rose-400 hover:underline">
                Remove Key
              </button>
            ) : (
              <span className="text-[10px] text-zinc-500">Stored locally in your browser</span>
            )}
            <button
              onClick={handleSaveSettings}
              className="px-3 py-1 bg-violet-600 hover:bg-violet-500 text-white rounded-lg font-semibold text-xs transition"
            >
              {savedKeyNotice ? "Saved! ✓" : "Save Key"}
            </button>
          </div>
        </div>
      )}

      {/* Messages Scroll Area */}
      <div className="relative z-10 max-h-56 overflow-y-auto space-y-2.5 pr-1 no-scrollbar">
        {messages.map((m, idx) => (
          <div
            key={idx}
            className={`flex items-start gap-2 ${m.role === "user" ? "justify-end" : "justify-start"}`}
          >
            {m.role === "assistant" && (
              <div className="w-6 h-6 rounded-lg bg-violet-600/20 border border-violet-500/30 flex items-center justify-center flex-shrink-0 mt-0.5">
                <span className="text-xs">🦈</span>
              </div>
            )}
            <div
              className={`max-w-[85%] rounded-2xl px-3 py-2 text-xs leading-relaxed ${
                m.role === "user"
                  ? "bg-violet-600 text-white rounded-br-none"
                  : "bg-zinc-900/90 border border-zinc-800 text-zinc-200 rounded-bl-none shadow-inner"
              }`}
            >
              <div className="whitespace-pre-wrap">{m.content}</div>
            </div>
          </div>
        ))}

        {loading && (
          <div className="flex items-center gap-2 text-xs text-violet-300">
            <div className="w-6 h-6 rounded-lg bg-violet-600/20 border border-violet-500/30 flex items-center justify-center">
              <span className="text-xs animate-spin">⏳</span>
            </div>
            <span className="italic animate-pulse">Finzo is thinking...</span>
          </div>
        )}
        <div ref={messagesEndRef} />
      </div>

      {/* Quick Prompts */}
      <div className="relative z-10 flex items-center gap-1.5 overflow-x-auto no-scrollbar pt-1">
        <button
          onClick={() => handleSend("Where is our next stop today?")}
          className="flex-shrink-0 px-2.5 py-1 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
        >
          📍 Next stop?
        </button>
        <button
          onClick={() => handleSend("What are the best food spots near Tenryu-ji?")}
          className="flex-shrink-0 px-2.5 py-1 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
        >
          🍜 Food tips
        </button>
        <button
          onClick={() => handleSend("How much money am I currently owed?")}
          className="flex-shrink-0 px-2.5 py-1 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
        >
          💰 Who owes me?
        </button>
        <button
          onClick={() => handleSend("Give me a backup itinerary in case of rain tomorrow")}
          className="flex-shrink-0 px-2.5 py-1 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
        >
          ☔ Rain backup
        </button>
      </div>

      {/* Input Form */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleSend();
        }}
        className="relative z-10 flex items-center gap-2 pt-1"
      >
        <input
          type="text"
          placeholder="Ask Finzo anything about Kyoto..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          className="flex-1 bg-zinc-950/80 border border-zinc-800 rounded-xl px-3 py-2 text-xs text-white placeholder-zinc-500 focus:outline-none focus:border-violet-500 transition-colors"
        />
        <button
          type="submit"
          disabled={!input.trim() || loading}
          className="h-8 w-8 rounded-xl bg-violet-600 hover:bg-violet-500 disabled:opacity-40 text-white flex items-center justify-center transition-all flex-shrink-0 shadow-md shadow-violet-950/40"
        >
          <span className="material-symbols-outlined text-[16px]">arrow_upward</span>
        </button>
      </form>
    </div>
  );
}
