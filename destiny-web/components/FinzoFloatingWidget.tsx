"use client";

import React, { useState, useEffect, useRef } from "react";

interface Message {
  role: "user" | "assistant";
  content: string;
}

export function FinzoFloatingWidget() {
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    {
      role: "assistant",
      content:
        "Hey Elena! 🦈 I'm **FINZO**, your AI travel companion for Kyoto. Ask me anything about our itinerary, temple queues, local dining, or splitting expenses!",
    },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (isOpen) {
      messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    }
  }, [messages, loading, isOpen]);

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
        body: JSON.stringify({ messages: newMessages }),
      });

      const data = await res.json();
      if (res.ok && data.reply) {
        setMessages((prev) => [...prev, { role: "assistant", content: data.reply }]);
      } else {
        setMessages((prev) => [
          ...prev,
          {
            role: "assistant",
            content: `⚠️ ${data.error || "Unable to reach Finzo right now. Please try again."}`,
          },
        ]);
      }
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          content: "⚠️ Connection error. Please check your network.",
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      {/* 1. Small Floating Trigger Widget in Bottom Right Corner */}
      {!isOpen && (
        <div className="fixed bottom-20 left-0 right-0 max-w-[430px] mx-auto pointer-events-none z-40 px-4 flex justify-end">
          <button
            onClick={() => setIsOpen(true)}
            aria-label="Open Finzo AI Chatbot"
            className="pointer-events-auto group relative flex items-center gap-2 p-1 pl-2.5 rounded-full bg-gradient-to-r from-violet-950/90 via-purple-900/90 to-[#121217] border border-violet-500/50 shadow-[0_4px_24px_rgba(139,92,246,0.45)] hover:border-violet-400 active:scale-95 transition-all"
          >
            {/* Tooltip Pill */}
            <span className="text-[11px] font-bold text-violet-200 tracking-tight group-hover:text-white transition-colors pr-0.5">
              Ask FINZO
            </span>

            {/* Mascot Avatar Circle */}
            <div className="relative w-11 h-11 rounded-full bg-gradient-to-br from-violet-600 via-purple-800 to-black p-0.5 ring-2 ring-violet-400/60 shadow-[0_0_12px_rgba(167,139,250,0.5)] flex items-center justify-center overflow-visible">
              <img
                alt="Finzo Mascot"
                className="w-9 h-9 object-contain animate-finzo-float"
                src="/brand/finzo-flamingo.png"
              />
              <span className="absolute -bottom-0.5 -right-0.5 w-3 h-3 bg-emerald-400 rounded-full ring-2 ring-[#09090b] shadow-[0_0_6px_#34d399]" />
            </div>
          </button>
        </div>
      )}

      {/* 2. Full Screen Pop-up Modal */}
      {isOpen && (
        <div className="fixed inset-0 z-50 flex justify-center bg-black/85 backdrop-blur-md animate-in fade-in duration-200">
          <div className="w-full max-w-[430px] h-full bg-[#09090b] text-[#fafafa] flex flex-col relative shadow-2xl border-x border-zinc-800/60 animate-in zoom-in-95 duration-200">
            {/* Top Bar Header */}
            <header className="h-16 px-4 bg-[#0c0c0f]/95 border-b border-zinc-800/80 backdrop-blur-xl flex items-center justify-between shrink-0 pt-safe">
              <div className="flex items-center gap-3">
                <div className="relative">
                  <div className="w-10 h-10 rounded-2xl bg-gradient-to-br from-violet-600/30 via-purple-900/40 to-black/60 p-1 border border-violet-400/40 shadow-[0_0_12px_rgba(167,139,250,0.35)] flex items-center justify-center">
                    <img
                      alt="Finzo Mascot"
                      className="w-8 h-8 object-contain animate-finzo-float"
                      src="/brand/finzo-flamingo.png"
                    />
                  </div>
                  <span className="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 bg-emerald-400 rounded-full ring-2 ring-[#0c0c11]" />
                </div>
                <div className="flex flex-col">
                  <div className="flex items-center gap-1.5">
                    <h2 className="text-sm font-bold text-white tracking-wide">FINZO AI Travel Bot</h2>
                    <span className="text-[10px] font-semibold text-emerald-400 bg-emerald-950/60 border border-emerald-500/30 px-1.5 py-0.2 rounded">
                      Live
                    </span>
                  </div>
                  <span className="text-[11px] text-zinc-400">Kyoto Autumn Expedition Guide</span>
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  onClick={() => setIsOpen(false)}
                  aria-label="Close Full Screen Chat"
                  className="w-9 h-9 rounded-xl bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 hover:text-white flex items-center justify-center transition-colors"
                >
                  <span className="material-symbols-outlined text-xl">close</span>
                </button>
              </div>
            </header>

            {/* Scrollable Message History Area */}
            <div className="flex-1 overflow-y-auto p-4 space-y-3.5 no-scrollbar">
              {messages.map((m, idx) => (
                <div
                  key={idx}
                  className={`flex items-start gap-2.5 ${m.role === "user" ? "justify-end" : "justify-start"}`}
                >
                  {m.role === "assistant" && (
                    <div className="w-8 h-8 rounded-xl bg-violet-600/20 border border-violet-500/30 flex items-center justify-center flex-shrink-0 shadow-sm mt-0.5">
                      <img
                        alt="Finzo"
                        className="w-6 h-6 object-contain"
                        src="/brand/finzo-flamingo.png"
                      />
                    </div>
                  )}
                  <div
                    className={`max-w-[82%] rounded-2xl px-3.5 py-2.5 text-xs leading-relaxed ${
                      m.role === "user"
                        ? "bg-violet-600 text-white rounded-br-none shadow-md shadow-violet-950/40"
                        : "bg-zinc-900/90 border border-zinc-800 text-zinc-100 rounded-bl-none shadow-md"
                    }`}
                  >
                    <div className="whitespace-pre-wrap">{m.content}</div>
                  </div>
                </div>
              ))}

              {loading && (
                <div className="flex items-center gap-2 text-xs text-violet-300">
                  <div className="w-7 h-7 rounded-xl bg-violet-600/20 border border-violet-500/30 flex items-center justify-center">
                    <span className="text-xs animate-spin">⏳</span>
                  </div>
                  <span className="italic animate-pulse">Finzo is thinking...</span>
                </div>
              )}
              <div ref={messagesEndRef} />
            </div>

            {/* Quick Suggestion Prompts */}
            <div className="px-4 py-2 border-t border-zinc-800/80 bg-zinc-950/60 flex items-center gap-2 overflow-x-auto no-scrollbar shrink-0">
              <button
                onClick={() => handleSend("Where is our next destination today?")}
                className="flex-shrink-0 px-3 py-1.5 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
              >
                📍 Next stop?
              </button>
              <button
                onClick={() => handleSend("What are the best food spots near Tenryu-ji?")}
                className="flex-shrink-0 px-3 py-1.5 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
              >
                🍜 Food tips
              </button>
              <button
                onClick={() => handleSend("How much money am I owed in group expenses?")}
                className="flex-shrink-0 px-3 py-1.5 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
              >
                💰 Who owes me?
              </button>
              <button
                onClick={() => handleSend("Suggest a rain backup plan for tomorrow in Uji")}
                className="flex-shrink-0 px-3 py-1.5 rounded-full bg-zinc-900 hover:bg-zinc-800 border border-zinc-800 text-zinc-300 text-[11px] transition-colors"
              >
                ☔ Rain backup
              </button>
            </div>

            {/* Bottom Input Field */}
            <div className="p-3 bg-[#0c0c0f] border-t border-zinc-800/80 pb-safe shrink-0">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  handleSend();
                }}
                className="flex items-center gap-2"
              >
                <input
                  type="text"
                  placeholder="Ask Finzo about Kyoto, expenses, navigation..."
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  className="flex-1 bg-zinc-900 border border-zinc-800 rounded-xl px-3.5 py-2.5 text-xs text-white placeholder-zinc-500 focus:outline-none focus:border-violet-500 transition-colors"
                />
                <button
                  type="submit"
                  disabled={!input.trim() || loading}
                  className="h-10 w-10 rounded-xl bg-violet-600 hover:bg-violet-500 disabled:opacity-40 text-white flex items-center justify-center transition-all flex-shrink-0 shadow-lg shadow-violet-950/50 active:scale-95"
                >
                  <span className="material-symbols-outlined text-lg">arrow_upward</span>
                </button>
              </form>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
