import { NextRequest, NextResponse } from "next/server";
import { getMongoDb } from "@/lib/mongodb";
import { verifyFirebaseToken } from "@/lib/firebaseAuthVerify";

export async function POST(request: NextRequest) {
  try {
    const verified = await verifyFirebaseToken(request);
    if (!verified) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }

    const body = await request.json();
    const trip = body?.trip;
    if (!trip?.id || !trip?.name || !trip?.destination) {
      return NextResponse.json({ error: "Valid trip payload is required." }, { status: 400 });
    }

    const db = await getMongoDb();
    const now = Date.now();
    const ownerId = trip.ownerId || verified.uid;
    const tripDoc = {
      ...trip,
      ownerId,
      inviteCode: (trip.inviteCode || "").trim().toUpperCase(),
      updatedAt: now,
      createdAt: trip.createdAt || now,
    };

    await db.collection("trips").updateOne(
      { id: tripDoc.id },
      { $set: tripDoc },
      { upsert: true }
    );

    if (body.wallet) {
      await db.collection("wallets").updateOne(
        { tripId: tripDoc.id },
        { $set: { ...body.wallet, tripId: tripDoc.id } },
        { upsert: true }
      );
    }

    if (body.journey) {
      await db.collection("journeys").updateOne(
        { tripId: tripDoc.id },
        { $set: { ...body.journey, tripId: tripDoc.id } },
        { upsert: true }
      );
    }

    if (body.adminParticipant) {
      const part = { ...body.adminParticipant, tripId: tripDoc.id, updatedAt: now };
      await db.collection("participants").updateOne(
        { tripId: tripDoc.id, userId: part.userId },
        { $set: part },
        { upsert: true }
      );
    }

    if (body.invitation && body.invitation.inviteCode) {
      const code = String(body.invitation.inviteCode).trim().toUpperCase();
      await db.collection("invitations").updateOne(
        { tripId: tripDoc.id },
        {
          $set: {
            ...body.invitation,
            tripId: tripDoc.id,
            inviteCode: code,
            inviteLink: `https://destiny.app/join/${code}`,
            updatedAt: now,
          },
        },
        { upsert: true }
      );
    }

    return NextResponse.json({ ok: true, trip: tripDoc });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Failed to save trip";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function PUT(request: NextRequest) {
  try {
    const verified = await verifyFirebaseToken(request);
    if (!verified) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }

    const body = await request.json();
    const db = await getMongoDb();

    if (body?.completedRecord?.tripId) {
      const rec = body.completedRecord;
      const now = rec.completedAtMillis || Date.now();
      await db.collection("trips").updateOne(
        { id: rec.tripId },
        { $set: { status: "COMPLETED", completedAtMillis: now, updatedAt: now } }
      );
      await db.collection("completedTrips").updateOne(
        { historyId: rec.historyId },
        { $set: { ...rec, ownerId: verified.uid, userId: verified.uid } },
        { upsert: true }
      );
      return NextResponse.json({ ok: true });
    }

    if (body?.tripId) {
      await db.collection("trips").updateOne(
        { id: body.tripId },
        { $set: { ...(body.updates || {}), updatedAt: Date.now() } }
      );
      return NextResponse.json({ ok: true });
    }

    return NextResponse.json({ error: "Invalid update payload." }, { status: 400 });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Failed to update trip";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
