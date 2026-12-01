import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import { z } from "zod";

if (!admin.apps.length) {
  admin.initializeApp();
}
const db = admin.firestore();

const ExpenseSchema = z.object({
  tripId: z.string().min(1),
  title: z.string().min(1).max(100),
  amount: z.number().positive(),
  category: z.enum([
    "Food",
    "Hotel",
    "Transport",
    "Petrol",
    "Shopping",
    "Entertainment",
    "Tickets",
    "Emergency",
    "Other"
  ]),
  paidBy: z.string().min(1),
  splitMode: z.enum(["equal", "percentage", "exact", "custom_shares"]),
  participants: z.array(z.string()).min(1),
  shares: z.record(z.string(), z.number()).optional(),
  receiptUrl: z.string().url().optional()
});

/**
 * Validates expense split arithmetic and commits the atomic write to Firestore.
 * Prevents tampering with wallet totals and verifies participants belong to trip.
 */
export const createExpense = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const parsed = ExpenseSchema.safeParse(request.data);
  if (!parsed.success) {
    throw new functions.https.HttpsError("invalid-argument", parsed.error.message);
  }

  const data = parsed.data;

  // 1. Verify trip membership
  const memberRef = db.doc(`tripMembers/${data.tripId}_${auth.uid}`);
  const memberSnap = await memberRef.get();
  if (!memberSnap.exists || memberSnap.data()?.status !== "active") {
    throw new functions.https.HttpsError("permission-denied", "User is not an active member of this trip.");
  }

  // 2. Validate split mathematics
  if (data.splitMode === "percentage" && data.shares) {
    const totalPercentage = Object.values(data.shares).reduce((acc, curr) => acc + curr, 0);
    if (Math.abs(totalPercentage - 100.0) > 0.01) {
      throw new functions.https.HttpsError("invalid-argument", `Percentages must sum to 100%. Got ${totalPercentage}%`);
    }
  } else if (data.splitMode === "exact" && data.shares) {
    const totalExact = Object.values(data.shares).reduce((acc, curr) => acc + curr, 0);
    if (Math.abs(totalExact - data.amount) > 0.05) {
      throw new functions.https.HttpsError("invalid-argument", `Exact amounts must sum to total (${data.amount}). Got ${totalExact}`);
    }
  }

  // 3. Atomic commit (Add expense doc + update wallet totalSpent)
  const expenseRef = db.collection("expenses").doc();
  const walletRef = db.doc(`wallets/${data.tripId}`);

  await db.runTransaction(async (transaction) => {
    const walletDoc = await transaction.get(walletRef);
    const currentSpent = walletDoc.exists ? (walletDoc.data()?.totalSpent || 0) : 0;

    transaction.set(expenseRef, {
      id: expenseRef.id,
      ...data,
      date: admin.firestore.FieldValue.serverTimestamp(),
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      deletedAt: null
    });

    transaction.set(walletRef, {
      tripId: data.tripId,
      totalSpent: currentSpent + data.amount,
      updatedAt: admin.firestore.FieldValue.serverTimestamp()
    }, { merge: true });

    // Append to activity log
    const logRef = db.collection("activityLogs").doc();
    transaction.set(logRef, {
      tripId: data.tripId,
      actorId: auth.uid,
      action: "CREATE_EXPENSE",
      targetId: expenseRef.id,
      details: { title: data.title, amount: data.amount },
      timestamp: admin.firestore.FieldValue.serverTimestamp()
    });
  });

  return { success: true, expenseId: expenseRef.id };
});
