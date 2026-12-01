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
    const kind = String(body?.kind || "");
    const db = await getMongoDb();

    if (kind === "expense_save" && body?.expense?.id) {
      await db.collection("expenses").updateOne(
        { id: body.expense.id },
        { $set: body.expense },
        { upsert: true }
      );
      if (body.wallet?.tripId) {
        await db.collection("wallets").updateOne(
          { tripId: body.wallet.tripId },
          { $set: body.wallet },
          { upsert: true }
        );
      }
      return NextResponse.json({ ok: true });
    }

    if (kind === "expense_delete" && body?.expenseId) {
      await db.collection("expenses").deleteOne({ id: String(body.expenseId) });
      if (body.wallet?.tripId) {
        await db.collection("wallets").updateOne(
          { tripId: body.wallet.tripId },
          { $set: body.wallet },
          { upsert: true }
        );
      }
      return NextResponse.json({ ok: true });
    }

    if (kind === "wallet_save" && body?.wallet?.tripId) {
      await db.collection("wallets").updateOne(
        { tripId: body.wallet.tripId },
        { $set: body.wallet },
        { upsert: true }
      );
      return NextResponse.json({ ok: true });
    }

    if (kind === "itinerary_save" && body?.item?.id) {
      await db.collection("itineraries").updateOne(
        { id: body.item.id },
        { $set: body.item },
        { upsert: true }
      );
      return NextResponse.json({ ok: true });
    }

    if (kind === "checkpoints_save" && body?.tripId) {
      const tripId = String(body.tripId);
      const list = Array.isArray(body.checkpoints) ? body.checkpoints : [];
      await db.collection("checkpoints").deleteMany({ tripId });
      if (list.length > 0) {
        await db.collection("checkpoints").insertMany(list);
      }
      return NextResponse.json({ ok: true });
    }

    if (kind === "journey_save" && body?.journey?.tripId) {
      await db.collection("journeys").updateOne(
        { tripId: body.journey.tripId },
        { $set: body.journey },
        { upsert: true }
      );
      return NextResponse.json({ ok: true });
    }

    if (kind === "message_send" && body?.message?.id) {
      await db.collection("groupMessages").updateOne(
        { id: body.message.id },
        { $set: body.message },
        { upsert: true }
      );
      return NextResponse.json({ ok: true });
    }

    return NextResponse.json({ error: "Unsupported data kind." }, { status: 400 });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Failed to save trip data";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
