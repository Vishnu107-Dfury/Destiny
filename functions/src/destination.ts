import * as functions from "firebase-functions";
import { GoogleGenAI } from "@google/genai";
import { z } from "zod";

const PersonalizeSchema = z.object({
  destination: z.string().min(1).max(120),
  interests: z.array(z.string()).default([]),
  durationDays: z.number().int().min(1).max(30).default(3)
});

const SurpriseSchema = z.object({
  destination: z.string().min(1).max(120),
  interests: z.array(z.string()).default([])
});

interface OpenMeteoGeoResult {
  results?: Array<{
    name: string;
    country?: string;
    country_code?: string;
    latitude: number;
    longitude: number;
  }>;
}

interface OpenMeteoForecastResult {
  current?: {
    temperature_2m?: number;
    relative_humidity_2m?: number;
    wind_speed_10m?: number;
    weather_code?: number;
  };
  daily?: {
    time?: string[];
    temperature_2m_max?: number[];
    temperature_2m_min?: number[];
    precipitation_probability_max?: number[];
    weather_code?: number[];
  };
}

function describeWeatherCode(code?: number): { condition: string; isRainy: boolean } {
  if (code === undefined || code === null) return { condition: "Clear", isRainy: false };
  if (code === 0) return { condition: "Clear Sky", isRainy: false };
  if (code <= 3) return { condition: "Partly Cloudy", isRainy: false };
  if (code <= 48) return { condition: "Misty / Foggy", isRainy: false };
  if (code <= 67) return { condition: "Rainy", isRainy: true };
  if (code <= 77) return { condition: "Snowy", isRainy: false };
  if (code <= 82) return { condition: "Rain Showers", isRainy: true };
  return { condition: "Thunderstorms", isRainy: true };
}

/**
 * Fetches live weather from Open-Meteo for Indian destinations.
 */
async function fetchRealWeather(destination: string) {
  try {
    const geoRes = await fetch(
      `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(destination)}&count=5&language=en&format=json`
    );
    const geoJson = (await geoRes.json()) as OpenMeteoGeoResult;
    const loc = geoJson.results?.find(
      (r) => r.country_code === "IN" || r.country?.toLowerCase() === "india"
    );
    if (!loc) return null;

    const forecastRes = await fetch(
      `https://api.open-meteo.com/v1/forecast?latitude=${loc.latitude}&longitude=${loc.longitude}&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto&forecast_days=4`
    );
    const forecast = (await forecastRes.json()) as OpenMeteoForecastResult;
    const curr = forecast.current;
    const decoded = describeWeatherCode(curr?.weather_code);
    const rainProb = forecast.daily?.precipitation_probability_max?.[0] ?? 0;

    const travelSuggestion = decoded.isRainy || rainProb >= 50
      ? `Rain is likely in ${loc.name}. Prioritize indoor museums, local cafes, and covered markets.`
      : `Great weather in ${loc.name} for outdoor landmarks, scenic walks, and street food.`;

    const forecastDays = (forecast.daily?.time ?? []).map((date, idx) => ({
      date,
      tempMax: Math.round(forecast.daily?.temperature_2m_max?.[idx] ?? 24),
      tempMin: Math.round(forecast.daily?.temperature_2m_min?.[idx] ?? 16),
      condition: describeWeatherCode(forecast.daily?.weather_code?.[idx]).condition,
      rainProb: forecast.daily?.precipitation_probability_max?.[idx] ?? 0
    }));

    return {
      location: `${loc.name}${loc.country ? `, ${loc.country}` : ""}`,
      latitude: loc.latitude,
      longitude: loc.longitude,
      currentTemp: Math.round(curr?.temperature_2m ?? 22),
      condition: decoded.condition,
      rainProbability: rainProb,
      windSpeedKm: Math.round(curr?.wind_speed_10m ?? 10),
      humidityPct: Math.round(curr?.relative_humidity_2m ?? 60),
      travelSuggestion,
      forecastDays,
      source: "Open-Meteo Live API"
    };
  } catch {
    return null;
  }
}

/**
 * Generates dynamic, AI-powered destination personalization using Gemini + live Open-Meteo weather.
 */
export const personalizeDestination = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const parsed = PersonalizeSchema.safeParse(request.data);
  if (!parsed.success) {
    throw new functions.https.HttpsError("invalid-argument", parsed.error.message);
  }

  const { destination, interests, durationDays } = parsed.data;
  const weather = await fetchRealWeather(destination);

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return {
      success: true,
      destination,
      weather,
      aiGenerated: false,
      message: "GEMINI_API_KEY is not configured in Firebase Secrets yet."
    };
  }

  const interestsText = interests.length > 0 ? interests.join(", ") : "General sightseeing, food, culture";

  const prompt = `You are a factual India-only travel curation engine for DESTINY.
Personalize a travel guide for "${destination}, India" (${durationDays} days).
User interests: ${interestsText}.
${weather ? `Current live weather: ${weather.currentTemp}°C, ${weather.condition}, rain probability ${weather.rainProbability}%.` : ""}

STRICT RULES:
1. DESTINY is strictly an India-only travel companion. Only include real places, landmarks, dishes, markets, and practical tips within India.
2. Never invent fake prices, opening hours, or fake current events. Use null if unknown.
3. Only include well-known real places, dishes, markets, and practical tips for "${destination}, India".
4. For "updates", if no verified current event is known, return an empty array [] rather than inventing news.

Return ONLY valid JSON matching this schema:
{
  "summary": "short 1-sentence welcome",
  "carousel": [
    { "name": "", "shortDescription": "", "location": "", "category": "", "bestTimeToVisit": null }
  ],
  "food": [
    { "name": "", "description": "", "location": "", "whyFamous": "", "priceRange": null, "isVegetarian": true, "isNonVeg": false, "category": "Dish|Restaurant|Street Food|Cafe" }
  ],
  "places": [
    { "name": "", "description": "", "category": "Attraction|Landmark|Nature|Museum|Hidden Gem", "distance": null, "openingHours": null, "entryFee": null, "bestTimeToVisit": null, "isVerified": true }
  ],
  "shopping": [
    { "itemName": "", "whyFamous": "", "markets": "", "priceRange": null }
  ],
  "updates": [
    { "title": "", "summary": "", "date": "", "source": "" }
  ],
  "miniItinerary": [
    { "slot": "Morning|Afternoon|Evening", "title": "", "description": "", "category": "" }
  ],
  "travelTips": [
    { "category": "Customs|Transport|Safety|Phrases", "tip": "" }
  ]
}`;

  try {
    const ai = new GoogleGenAI({ apiKey });
    const response = await ai.models.generateContent({
      model: "gemini-2.5-flash",
      contents: prompt,
      config: { responseMimeType: "application/json" }
    });

    const data = JSON.parse(response.text || "{}");
    return {
      success: true,
      destination,
      weather,
      aiGenerated: true,
      data
    };
  } catch (error: unknown) {
    const msg = error instanceof Error ? error.message : "Failed to personalize destination.";
    throw new functions.https.HttpsError("internal", msg);
  }
});

/**
 * Generates a single surprise destination-specific recommendation.
 */
export const surpriseMeDestination = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const parsed = SurpriseSchema.safeParse(request.data);
  if (!parsed.success) {
    throw new functions.https.HttpsError("invalid-argument", parsed.error.message);
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new functions.https.HttpsError("failed-precondition", "GEMINI_API_KEY is not configured.");
  }

  const { destination, interests } = parsed.data;
  const ai = new GoogleGenAI({ apiKey });
  const response = await ai.models.generateContent({
    model: "gemini-2.5-flash",
    contents: `Pick one underrated attraction, unique local dish, hidden market, or cultural experience in "${destination}, India" (strictly inside India; interests: ${interests.join(", ") || "any"}). Return JSON: {"title":"","category":"","description":"","whySpecial":""}`,
    config: { responseMimeType: "application/json" }
  });

  return {
    success: true,
    surprise: JSON.parse(response.text || "{}")
  };
});
