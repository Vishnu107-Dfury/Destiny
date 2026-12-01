import { NextResponse } from "next/server";
import { getMongoDb } from "@/lib/mongodb";

export async function GET() {
  try {
    const db = await getMongoDb();
    await db.command({ ping: 1 });
    return NextResponse.json({
      ok: true,
      service: "destiny-api",
      database: "mongodb",
      timestamp: Date.now(),
    });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "Database health check failed";
    return NextResponse.json({ ok: false, error: message }, { status: 500 });
  }
}
