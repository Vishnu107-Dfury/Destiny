import { NextRequest, NextResponse } from "next/server";
import { getMongoDb } from "@/lib/mongodb";
import { verifyFirebaseToken } from "@/lib/firebaseAuthVerify";

interface AuthSessionBody {
  action: "register" | "check_google" | "acquire_lock" | "release_lock" | "delete_account";
  email?: string;
  displayName?: string;
  photoUrl?: string;
  provider?: string;
  deviceId?: string;
  deviceName?: string;
}

export async function POST(request: NextRequest) {
  try {
    const verified = await verifyFirebaseToken(request);
    if (!verified) {
      return NextResponse.json({ error: "Unauthorized: invalid Firebase ID token." }, { status: 401 });
    }

    const body = (await request.json()) as AuthSessionBody;
    const db = await getMongoDb();
    const users = db.collection("users");
    const emailLower = (verified.email || body.email || "").trim().toLowerCase();
    const now = Date.now();

    if (body.action === "register") {
      const displayName = (body.displayName || verified.name || emailLower.split("@")[0] || "Traveler").trim();
      await users.updateOne(
        { uid: verified.uid },
        {
          $set: {
            uid: verified.uid,
            email: emailLower,
            emailLower,
            displayName,
            photoUrl: body.photoUrl || verified.picture || "",
            provider: "password",
            registeredProvider: "password",
            platform: "android",
            isLoggedIn: false,
            activeDeviceId: "",
            activeDeviceName: "",
            isDeleted: false,
            updatedAt: now,
            lastLoginAt: now,
          },
          $setOnInsert: { createdAt: now },
        },
        { upsert: true }
      );
      return NextResponse.json({ ok: true, email: emailLower });
    }

    if (body.action === "check_google") {
      if (!emailLower) {
        return NextResponse.json({ alreadyRegisteredWithPassword: false });
      }
      const existing = await users.findOne({
        isDeleted: { $ne: true },
        $or: [
          { uid: verified.uid, $or: [{ registeredProvider: "password" }, { provider: "password" }] },
          { emailLower, $or: [{ registeredProvider: "password" }, { provider: "password" }] },
        ],
      });
      return NextResponse.json({
        alreadyRegisteredWithPassword: Boolean(existing),
      });
    }

    if (body.action === "acquire_lock") {
      const myDeviceId = (body.deviceId || "").trim();
      const myDeviceName = (body.deviceName || "another phone").trim();
      if (!myDeviceId) {
        return NextResponse.json({ error: "Device ID is required." }, { status: 400 });
      }

      const conflicting = await users.findOne({
        isDeleted: { $ne: true },
        isLoggedIn: true,
        activeDeviceId: { $nin: ["", myDeviceId], $exists: true },
        $or: [{ uid: verified.uid }, ...(emailLower ? [{ emailLower }] : [])],
      });

      if (conflicting) {
        const holder = conflicting.activeDeviceName || "another phone";
        return NextResponse.json(
          {
            error: `This email is already logged in on ${holder}. Log out from that device first to sign in here.`,
            code: "DEVICE_LOCKED",
          },
          { status: 409 }
        );
      }

      const existingDoc = await users.findOne({ uid: verified.uid });
      const resolvedName =
        body.displayName?.trim() ||
        existingDoc?.displayName ||
        verified.name ||
        emailLower.split("@")[0] ||
        "Traveler";

      await users.updateOne(
        { uid: verified.uid },
        {
          $set: {
            uid: verified.uid,
            email: emailLower,
            emailLower,
            displayName: resolvedName,
            photoUrl: body.photoUrl || verified.picture || existingDoc?.photoUrl || "",
            provider: body.provider || verified.signInProvider || existingDoc?.provider || "password",
            registeredProvider:
              existingDoc?.registeredProvider || body.provider || verified.signInProvider || "password",
            platform: "android",
            isLoggedIn: true,
            activeDeviceId: myDeviceId,
            activeDeviceName: myDeviceName,
            isDeleted: false,
            lastLoginAt: now,
            updatedAt: now,
          },
          $setOnInsert: { createdAt: now },
        },
        { upsert: true }
      );

      return NextResponse.json({ ok: true, uid: verified.uid, email: emailLower });
    }

    if (body.action === "release_lock") {
      const myDeviceId = (body.deviceId || "").trim();
      await users.updateMany(
        {
          $or: [{ uid: verified.uid }, ...(emailLower ? [{ emailLower }] : [])],
          ...(myDeviceId ? { $or: [{ activeDeviceId: myDeviceId }, { activeDeviceId: "" }] } : {}),
        },
        {
          $set: {
            isLoggedIn: false,
            activeDeviceId: "",
            activeDeviceName: "",
            loggedOutAt: now,
            updatedAt: now,
          },
        }
      );
      return NextResponse.json({ ok: true });
    }

    if (body.action === "delete_account") {
      const uid = verified.uid;
      const ownedTrips = await db.collection("trips").find({ ownerId: uid }).project({ id: 1 }).toArray();
      const ownedTripIds = ownedTrips.map((t) => String(t.id));

      if (ownedTripIds.length > 0) {
        await Promise.all([
          db.collection("trips").deleteMany({ id: { $in: ownedTripIds } }),
          db.collection("invitations").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("participants").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("wallets").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("expenses").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("itineraries").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("checkpoints").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("journeys").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("groupMessages").deleteMany({ tripId: { $in: ownedTripIds } }),
          db.collection("completedTrips").deleteMany({ ownerId: uid }),
        ]);
      }

      await db.collection("participants").deleteMany({ userId: uid });
      await db.collection("completedTrips").deleteMany({ userId: uid });
      await users.deleteOne({ uid });

      return NextResponse.json({ ok: true });
    }

    return NextResponse.json({ error: "Unsupported session action." }, { status: 400 });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Auth session error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
