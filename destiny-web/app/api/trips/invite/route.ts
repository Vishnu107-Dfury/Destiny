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
    const tripId = String(body?.tripId || "").trim();
    const action = String(body?.action || "").trim();
    if (!tripId || !action) {
      return NextResponse.json({ error: "tripId and action are required." }, { status: 400 });
    }

    const db = await getMongoDb();
    const now = Date.now();

    if (action === "rotate") {
      const code = String(
        body?.inviteCode || `DST-${crypto.randomUUID().replace(/-/g, "").slice(0, 6).toUpperCase()}`
      ).toUpperCase();
      const invId = String(body?.invitationId || `inv_${crypto.randomUUID().slice(0, 8)}`);
      const inv = {
        invitationId: invId,
        tripId,
        adminUserId: verified.uid,
        inviteCode: code,
        inviteLink: `https://destiny.app/join/${code}`,
        isRevoked: false,
        joinEnabled: true,
        updatedAt: now,
      };
      await db.collection("invitations").updateOne({ tripId }, { $set: inv }, { upsert: true });
      await db.collection("trips").updateOne(
        { id: tripId },
        { $set: { inviteCode: code, invitationId: invId, joinEnabled: true, updatedAt: now } }
      );
      return NextResponse.json({ ok: true, invitation: inv });
    }

    if (action === "revoke") {
      await db.collection("invitations").updateOne(
        { tripId },
        { $set: { isRevoked: true, joinEnabled: false, updatedAt: now } }
      );
      await db.collection("trips").updateOne(
        { id: tripId },
        { $set: { joinEnabled: false, updatedAt: now } }
      );
      return NextResponse.json({ ok: true });
    }

    if (action === "set_join_enabled") {
      const enabled = Boolean(body?.enabled);
      await db.collection("invitations").updateOne(
        { tripId },
        { $set: { joinEnabled: enabled, updatedAt: now } }
      );
      await db.collection("trips").updateOne(
        { id: tripId },
        { $set: { joinEnabled: enabled, updatedAt: now } }
      );
      return NextResponse.json({ ok: true });
    }

    return NextResponse.json({ error: "Invalid invitation action." }, { status: 400 });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Invitation update failed";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
