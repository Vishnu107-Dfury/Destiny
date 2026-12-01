import * as functions from "firebase-functions";
import { z } from "zod";
import { getMongoDb } from "./mongodb";

const UserSyncSchema = z.object({
  email: z.string().email().optional().nullable(),
  displayName: z.string().max(120).optional().nullable(),
  photoUrl: z.string().url().optional().nullable(),
  provider: z.string().min(1).default("password"),
  platform: z.enum(["android", "web"]).default("android"),
  phoneNumber: z.string().optional().nullable()
});

/**
 * Upserts the authenticated Firebase user's profile details into MongoDB (`users` collection).
 */
export const syncUserToMongoDB = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const parsed = UserSyncSchema.safeParse(request.data ?? {});
  if (!parsed.success) {
    throw new functions.https.HttpsError("invalid-argument", parsed.error.message);
  }

  const data = parsed.data;
  const db = await getMongoDb();
  const usersCollection = db.collection("users");

  const now = new Date();
  const email = data.email ?? auth.token.email ?? null;
  const displayName = data.displayName ?? auth.token.name ?? (email ? email.split("@")[0] : "Traveler");
  const photoUrl = data.photoUrl ?? auth.token.picture ?? null;

  await usersCollection.updateOne(
    { uid: auth.uid },
    {
      $set: {
        uid: auth.uid,
        email,
        displayName,
        photoUrl,
        provider: data.provider,
        platform: data.platform,
        phoneNumber: data.phoneNumber ?? auth.token.phone_number ?? null,
        lastLoginAt: now,
        updatedAt: now
      },
      $setOnInsert: {
        createdAt: now
      }
    },
    { upsert: true }
  );

  const savedUser = await usersCollection.findOne({ uid: auth.uid }, { projection: { _id: 0 } });
  return {
    success: true,
    user: savedUser
  };
});

/**
 * Fetches the authenticated user's profile from MongoDB (`users` collection).
 */
export const getUserProfileFromMongoDB = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const db = await getMongoDb();
  const user = await db.collection("users").findOne({ uid: auth.uid }, { projection: { _id: 0 } });

  return {
    success: true,
    user: user ?? null
  };
});
