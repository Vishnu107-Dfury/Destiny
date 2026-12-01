import { NextRequest, NextResponse } from "next/server";
import { getMongoDb } from "@/lib/mongodb";
import { verifyFirebaseToken } from "@/lib/firebaseAuthVerify";

/**
 * GET /api/sync
 * Returns all trips, invitations, participants, wallets, expenses, itineraries,
 * checkpoints, journeys, groupMessages, and completedTrips relevant to the authenticated user.
 */
export async function GET(request: NextRequest) {
  try {
    const verified = await verifyFirebaseToken(request);
    if (!verified) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }

    const uid = verified.uid;
    const db = await getMongoDb();

    // Find all tripIds the user participates in (not blocked)
    const userParticipations = await db
      .collection("participants")
      .find({ userId: uid, isBlocked: { $ne: true } }, { projection: { _id: 0, tripId: 1 } })
      .toArray();
    const joinedTripIds = userParticipations.map((p) => String(p.tripId)).filter(Boolean);

    const tripFilter =
      joinedTripIds.length > 0
        ? { $or: [{ ownerId: uid }, { id: { $in: joinedTripIds } }] }
        : { ownerId: uid };

    const trips = await db
      .collection("trips")
      .find(tripFilter, { projection: { _id: 0 } })
      .sort({ createdAt: -1 })
      .toArray();

    const allTripIds = Array.from(new Set([...trips.map((t) => String(t.id)), ...joinedTripIds]));

    if (allTripIds.length === 0) {
      const completedTrips = await db
        .collection("completedTrips")
        .find({ $or: [{ userId: uid }, { ownerId: uid }] }, { projection: { _id: 0 } })
        .sort({ completedAtMillis: -1 })
        .toArray();

      return NextResponse.json({
        trips: [],
        wallets: [],
        expenses: [],
        itineraries: [],
        checkpoints: [],
        journeys: [],
        participants: [],
        invitations: [],
        groupMessages: [],
        completedTrips,
      });
    }

    const [
      wallets,
      expenses,
      itineraries,
      checkpoints,
      journeys,
      participants,
      invitations,
      groupMessages,
      completedTrips,
    ] = await Promise.all([
      db.collection("wallets").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db
        .collection("expenses")
        .find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } })
        .sort({ date: -1 })
        .toArray(),
      db.collection("itineraries").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db.collection("checkpoints").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db.collection("journeys").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db.collection("participants").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db.collection("invitations").find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } }).toArray(),
      db
        .collection("groupMessages")
        .find({ tripId: { $in: allTripIds } }, { projection: { _id: 0 } })
        .sort({ timestampMillis: 1 })
        .toArray(),
      db
        .collection("completedTrips")
        .find({ $or: [{ userId: uid }, { tripId: { $in: allTripIds } }] }, { projection: { _id: 0 } })
        .sort({ completedAtMillis: -1 })
        .toArray(),
    ]);

    return NextResponse.json({
      trips,
      wallets,
      expenses,
      itineraries,
      checkpoints,
      journeys,
      participants,
      invitations,
      groupMessages,
      completedTrips,
    });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Sync failed";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
