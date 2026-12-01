import { NextRequest, NextResponse } from "next/server";
import { getMongoDb } from "@/lib/mongodb";

interface SaveUserPayload {
  uid?: string;
  email: string;
  displayName?: string;
  photoUrl?: string;
  provider?: string;
  platform?: "android" | "web";
  phoneNumber?: string;
}

/**
 * POST /api/users
 * Upserts a user's details in MongoDB (`users` collection).
 */
export async function POST(request: NextRequest) {
  try {
    const body = (await request.json()) as SaveUserPayload;

    if (!body?.email && !body?.uid) {
      return NextResponse.json(
        { error: "Either email or uid is required." },
        { status: 400 }
      );
    }

    const db = await getMongoDb();
    const usersCollection = db.collection("users");
    const now = new Date();

    const filter = body.uid ? { uid: body.uid } : { email: body.email };
    const uid = body.uid || `web_${Buffer.from(body.email).toString("base64url")}`;
    const displayName =
      body.displayName || (body.email ? body.email.split("@")[0] : "Traveler");

    await usersCollection.updateOne(
      filter,
      {
        $set: {
          uid,
          email: body.email ?? null,
          displayName,
          photoUrl: body.photoUrl ?? null,
          provider: body.provider ?? "password",
          platform: body.platform ?? "web",
          phoneNumber: body.phoneNumber ?? null,
          lastLoginAt: now,
          updatedAt: now,
        },
        $setOnInsert: {
          createdAt: now,
        },
      },
      { upsert: true }
    );

    const savedUser = await usersCollection.findOne(
      { uid },
      { projection: { _id: 0 } }
    );

    return NextResponse.json({ success: true, user: savedUser });
  } catch (error: unknown) {
    const message =
      error instanceof Error ? error.message : "Failed to save user details";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

/**
 * GET /api/users?uid=... or ?email=...
 * Retrieves a user's profile or lists recent users from MongoDB.
 */
export async function GET(request: NextRequest) {
  try {
    const { searchParams } = new URL(request.url);
    const uid = searchParams.get("uid");
    const email = searchParams.get("email");

    const db = await getMongoDb();
    const usersCollection = db.collection("users");

    if (uid || email) {
      const query = uid ? { uid } : { email };
      const user = await usersCollection.findOne(query, {
        projection: { _id: 0 },
      });
      if (!user) {
        return NextResponse.json({ error: "User not found." }, { status: 404 });
      }
      return NextResponse.json({ user });
    }

    const users = await usersCollection
      .find({}, { projection: { _id: 0 } })
      .sort({ updatedAt: -1 })
      .limit(50)
      .toArray();

    return NextResponse.json({ users });
  } catch (error: unknown) {
    const message =
      error instanceof Error ? error.message : "Failed to fetch users";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
