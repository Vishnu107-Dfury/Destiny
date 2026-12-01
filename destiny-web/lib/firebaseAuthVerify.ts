import crypto from "node:crypto";
import { NextRequest } from "next/server";

const FIREBASE_PROJECT_ID = process.env.FIREBASE_PROJECT_ID || "destiny-a2f1a";
const CERTS_URL =
  "https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com";

let cachedCerts: Record<string, string> = {};
let certsExpiresAt = 0;

async function getFirebasePublicCerts(): Promise<Record<string, string>> {
  const now = Date.now();
  if (now < certsExpiresAt && Object.keys(cachedCerts).length > 0) {
    return cachedCerts;
  }

  const res = await fetch(CERTS_URL, { cache: "no-store" });
  if (!res.ok) {
    throw new Error(`Failed to fetch Firebase public keys (${res.status})`);
  }

  const cacheControl = res.headers.get("cache-control") || "";
  const maxAgeMatch = /max-age=(\d+)/i.exec(cacheControl);
  const maxAgeSec = maxAgeMatch ? Number(maxAgeMatch[1]) : 3600;

  cachedCerts = (await res.json()) as Record<string, string>;
  certsExpiresAt = now + Math.max(60, maxAgeSec) * 1000;
  return cachedCerts;
}

function decodeBase64UrlJson<T>(segment: string): T {
  const padded = segment.replace(/-/g, "+").replace(/_/g, "/");
  const json = Buffer.from(padded, "base64").toString("utf8");
  return JSON.parse(json) as T;
}

export interface VerifiedFirebaseUser {
  uid: string;
  email: string;
  name?: string;
  picture?: string;
  signInProvider?: string;
}

/**
 * Verifies a Firebase Auth ID token sent via `Authorization: Bearer <idToken>`.
 * Uses Google's official securetoken public X.509 certificates without requiring a service-account file.
 */
export async function verifyFirebaseToken(
  request: NextRequest
): Promise<VerifiedFirebaseUser | null> {
  const authHeader = request.headers.get("authorization") || "";
  if (!authHeader.toLowerCase().startsWith("bearer ")) {
    return null;
  }
  const token = authHeader.slice(7).trim();
  const parts = token.split(".");
  if (parts.length !== 3) {
    return null;
  }

  try {
    const [headerSeg, payloadSeg, sigSeg] = parts;
    const header = decodeBase64UrlJson<{ alg?: string; kid?: string }>(headerSeg);
    const payload = decodeBase64UrlJson<{
      aud?: string;
      iss?: string;
      sub?: string;
      exp?: number;
      iat?: number;
      email?: string;
      name?: string;
      picture?: string;
      firebase?: { sign_in_provider?: string };
    }>(payloadSeg);

    if (header.alg !== "RS256" || !header.kid) {
      return null;
    }

    const nowSec = Math.floor(Date.now() / 1000);
    if (!payload.exp || payload.exp <= nowSec - 30) {
      return null;
    }
    if (payload.aud !== FIREBASE_PROJECT_ID) {
      return null;
    }
    if (payload.iss !== `https://securetoken.google.com/${FIREBASE_PROJECT_ID}`) {
      return null;
    }
    if (!payload.sub || typeof payload.sub !== "string") {
      return null;
    }

    const certs = await getFirebasePublicCerts();
    const pem = certs[header.kid];
    if (!pem) {
      return null;
    }

    const verifier = crypto.createVerify("RSA-SHA256");
    verifier.update(`${headerSeg}.${payloadSeg}`);
    verifier.end();

    const sigBytes = Buffer.from(
      sigSeg.replace(/-/g, "+").replace(/_/g, "/"),
      "base64"
    );
    if (!verifier.verify(pem, sigBytes)) {
      return null;
    }

    return {
      uid: payload.sub,
      email: (payload.email || "").trim().toLowerCase(),
      name: payload.name,
      picture: payload.picture,
      signInProvider: payload.firebase?.sign_in_provider,
    };
  } catch {
    return null;
  }
}
