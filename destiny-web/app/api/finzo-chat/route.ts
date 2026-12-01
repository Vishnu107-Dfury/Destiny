import { NextRequest, NextResponse } from "next/server";

const FINZO_SYSTEM_PROMPT = `You are FINZO, a friendly, ultra-smart 3D cartoon astronaut shark travel companion in Destiny (the AI travel app).
You are currently guiding Elena and her 3 friends (Marcus, Kenji, Sophie) on their Kyoto Autumn Expedition (Day 3 of 7).
Current context:
- Location: Kyoto, Arashiyama & Sagano area
- Today's highlights: Arashiyama Bamboo Grove (completed), Tenryu-ji Temple (now), Nishiki Market (lunch at 1:15 PM), Sagano Scenic Train (3:30 PM), Gion Kaiseki dinner (7:00 PM).
- Shared expenses: Group spent $1,840.50. Elena is owed +$142.00.
- Tone: Helpful, enthusiastic, concise, witty, formatted for a compact mobile chat interface. Use bullet points or short paragraphs where appropriate.`;

export async function POST(req: NextRequest) {
  try {
    const { messages, provider = "gemini", apiKey: clientKey } = await req.json();

    if (!messages || !Array.isArray(messages)) {
      return NextResponse.json({ error: "Messages array is required" }, { status: 400 });
    }

    const apiKey = clientKey || process.env.GEMINI_API_KEY || process.env.OPENAI_API_KEY;

    // 1. Google Gemini API integration
    if (provider === "gemini" || (!clientKey && process.env.GEMINI_API_KEY)) {
      const geminiKey = clientKey || process.env.GEMINI_API_KEY;
      if (geminiKey) {
        // Format messages for Gemini API
        const contents = messages
          .filter((m: { role: string }) => m.role === "user" || m.role === "assistant")
          .map((m: { role: string; content: string }) => ({
            role: m.role === "assistant" ? "model" : "user",
            parts: [{ text: m.content }],
          }));

        const response = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent?key=${geminiKey}`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              system_instruction: { parts: [{ text: FINZO_SYSTEM_PROMPT }] },
              contents,
              generationConfig: {
                temperature: 0.7,
                maxOutputTokens: 500,
              },
            }),
          }
        );

        const data = await response.json();
        if (!response.ok) {
          return NextResponse.json(
            { error: data.error?.message || "Failed to call Gemini API" },
            { status: response.status }
          );
        }

        const reply =
          data.candidates?.[0]?.content?.parts?.[0]?.text ||
          "Finzo received your transmission, but didn't get any text back!";

        return NextResponse.json({ reply, provider: "gemini" });
      }
    }

    // 2. OpenAI ChatGPT integration
    if (provider === "openai" || (!clientKey && process.env.OPENAI_API_KEY)) {
      const openAiKey = clientKey || process.env.OPENAI_API_KEY;
      if (openAiKey) {
        const response = await fetch("https://api.openai.com/v1/chat/completions", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${openAiKey}`,
          },
          body: JSON.stringify({
            model: "gpt-4o-mini",
            messages: [{ role: "system", content: FINZO_SYSTEM_PROMPT }, ...messages],
            max_tokens: 500,
            temperature: 0.7,
          }),
        });

        const data = await response.json();
        if (!response.ok) {
          return NextResponse.json(
            { error: data.error?.message || "Failed to call OpenAI API" },
            { status: response.status }
          );
        }

        const reply =
          data.choices?.[0]?.message?.content ||
          "Finzo received your transmission, but got no reply from OpenAI!";

        return NextResponse.json({ reply, provider: "openai" });
      }
    }

    // 3. Fallback smart assistant when no API key is configured yet
    const lastUserMessage = messages[messages.length - 1]?.content?.toLowerCase() || "";
    let simulatedReply = "";

    if (lastUserMessage.includes("ramen") || lastUserMessage.includes("food") || lastUserMessage.includes("eat") || lastUserMessage.includes("lunch")) {
      simulatedReply = "🦈 **Finzo Scout:** For lunch near Nishiki Market, try *Gyoza ChaoChao* or head straight to our reserved table #K-88 at Chef Morimoto's stall! Also, don't miss the fresh matcha warabimochi.";
    } else if (lastUserMessage.includes("weather") || lastUserMessage.includes("rain")) {
      simulatedReply = "☀️ **Finzo Radar:** Currently 21°C and clear in Saga-Arashiyama! However, light showers are projected tomorrow afternoon in Uji. I recommend our indoor museum swap if you visit Uji tomorrow.";
    } else if (lastUserMessage.includes("expense") || lastUserMessage.includes("split") || lastUserMessage.includes("money") || lastUserMessage.includes("owe")) {
      simulatedReply = "💰 **Finzo Ledger:** Total group spend is $1,840.50 (¥283,500). Elena, you are owed **+$142.00** total ($86 from Marcus, $56 from Kenji). Sophie is already fully settled!";
    } else if (lastUserMessage.includes("next") || lastUserMessage.includes("where") || lastUserMessage.includes("schedule")) {
      simulatedReply = "📍 **Finzo Nav:** You're en route to **Tenryu-ji Temple Zen Gardens** (ETA 11:00 AM, 1.2 km). 4x VIP gate tickets are ready in your wallet pass!";
    } else {
      simulatedReply = `🦈 **Finzo:** Ready to assist on your Kyoto Expedition! I can help you with temple tips, group bill splits, navigation shortcuts, or local Kansai food recommendations. What would you like to explore next?`;
    }

    return NextResponse.json({
      reply: simulatedReply,
      provider: "live",
    });
  } catch (err: unknown) {
    const error = err as Error;
    return NextResponse.json({ error: error.message || "Internal server error" }, { status: 500 });
  }
}
