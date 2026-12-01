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
    const tripId = String(body?.tripId || "").trim();
    const userId = String(body?.userId || "").trim();
    const action = String(body?.action || "").trim();
    if (!tripId || !userId || !action) {
      return NextResponse.json({ error: "tripId, userId, and action are required." }, { status: 400 });
    }

    const db = await getMongoDb();
    const participantsCol = db.collection("participants");

    if (action === "remove") {
      await participantsCol.deleteOne({ tripId, userId, role: { $ne: "ADMIN" } });
    } else if (action === "approve") {
      await participantsCol.updateOne(
        { tripId, userId },
        { $set: { joinStatus: "APPROVED", isBlocked: false, updatedAt: Date.now() } }
      );
    } else if (action === "reject") {
      await participantsCol.updateOne(
        { tripId, userId },
        { $set: { joinStatus: "REJECTED", updatedAt: Date.now() } }
      );
    } else if (action === "block") {
      await participantsCol.updateOne(
        { tripId, userId, role: { $ne: "ADMIN" } },
        { $set: { isBlocked: true, joinStatus: "REJECTED", updatedAt: Date.now() } }
      );
    }

    const approvedCount = Math.max(
      1,
      await participantsCol.countDocuments({ tripId, isBlocked: { $ne: true }, joinStatus: "APPROVED" })
    );
    await db.collection("trips").updateOne(
      { id: tripId },
      { $set: { memberCount: approvedCount, updatedAt: Date.now() } }
    );

    return NextResponse.json({ ok: true, memberCount: approvedCount });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Participant update failed";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
