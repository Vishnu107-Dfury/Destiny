import crypto from "node:crypto";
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
    const rawCode = String(body?.inviteCode || "").trim();
    const displayName = String(body?.displayName || verified.name || "Traveler").trim();

    const cleanCode = rawCode.toLowerCase().includes("/join/")
      ? rawCode.split("/join/").pop()!.split("?")[0].trim().toUpperCase()
      : rawCode.trim().toUpperCase();

    if (cleanCode.length < 4) {
      return NextResponse.json({ error: "Please enter a valid invitation code." }, { status: 400 });
    }

    const db = await getMongoDb();

    // Lookup invitation first, fallback to trips collection by inviteCode
    let invitation: Record<string, unknown> | null = await db
      .collection("invitations")
      .findOne({ inviteCode: cleanCode }, { projection: { _id: 0 } });

    let trip: Record<string, unknown> | null = invitation
      ? await db.collection("trips").findOne({ id: invitation.tripId }, { projection: { _id: 0 } })
      : await db.collection("trips").findOne({ inviteCode: cleanCode }, { projection: { _id: 0 } });

    if (!invitation && trip) {
      invitation = {
        invitationId: trip.invitationId || `inv_${cleanCode.slice(0, 6)}`,
        tripId: trip.id,
        adminUserId: trip.ownerId,
        inviteCode: cleanCode,
        inviteLink: `https://destiny.app/join/${cleanCode}`,
        isRevoked: false,
        joinEnabled: trip.joinEnabled !== false,
      };
    }

    if (!invitation || !trip) {
      return NextResponse.json({ error: "Invalid or expired invitation code." }, { status: 404 });
    }

    if (invitation.isRevoked || invitation.joinEnabled === false || trip.joinEnabled === false) {
      return NextResponse.json(
        { error: "This group invitation has been disabled or revoked by the admin." },
        { status: 403 }
      );
    }

    const uid = verified.uid;
    const participantsCol = db.collection("participants");
    const existing = await participantsCol.findOne(
      { tripId: trip.id, userId: uid },
      { projection: { _id: 0 } }
    );

    if (existing?.isBlocked) {
      return NextResponse.json(
        { error: "You have been blocked from rejoining this trip by the group admin." },
        { status: 403 }
      );
    }

    const status = trip.joinApprovalRequired ? "PENDING" : "APPROVED";
    const role = trip.ownerId === uid ? "ADMIN" : "MEMBER";
    const participantDoc = {
      participantId: existing?.participantId || `part_${crypto.randomUUID().slice(0, 8)}`,
      tripId: trip.id,
      userId: uid,
      displayName,
      role,
      joinStatus: status,
      isBlocked: false,
      updatedAt: Date.now(),
    };

    await participantsCol.updateOne(
      { tripId: trip.id, userId: uid },
      { $set: participantDoc },
      { upsert: true }
    );

    const allParticipants = await participantsCol
      .find({ tripId: trip.id }, { projection: { _id: 0 } })
      .toArray();

    const approvedCount = Math.max(
      1,
      allParticipants.filter((p) => !p.isBlocked && p.joinStatus === "APPROVED").length
    );
    const oldCount = Math.max(1, Number(trip.memberCount || 1));
    const perPerson = Number(trip.budget || 0) > 0 ? Number(trip.budget) / oldCount : 0;
    const updatedBudget = perPerson > 0 ? perPerson * approvedCount : Number(trip.budget || 0);

    await db.collection("trips").updateOne(
      { id: trip.id },
      { $set: { memberCount: approvedCount, budget: updatedBudget, updatedAt: Date.now() } }
    );
    trip = { ...trip, memberCount: approvedCount, budget: updatedBudget };

    const wallet = await db.collection("wallets").findOne({ tripId: trip.id }, { projection: { _id: 0 } });
    const journey = await db.collection("journeys").findOne({ tripId: trip.id }, { projection: { _id: 0 } });

    return NextResponse.json({
      ok: true,
      trip,
      invitation,
      participants: allParticipants,
      wallet: wallet || null,
      journey: journey || null,
    });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Failed to join trip";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
