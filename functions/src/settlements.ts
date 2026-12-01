import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

const db = admin.firestore();

interface SettlementTransaction {
  fromUser: string;
  toUser: string;
  amount: number;
  status: "pending" | "confirmed";
}

/**
 * Cloud Function to calculate simplified debts for a trip.
 * Reduces O(N^2) debts to at most N-1 transactions.
 */
export const calculateTripSettlements = functions.https.onCall(async (request) => {
  const auth = request.auth;
  if (!auth) {
    throw new functions.https.HttpsError("unauthenticated", "Authentication required.");
  }

  const tripId = request.data.tripId;
  if (!tripId) {
    throw new functions.https.HttpsError("invalid-argument", "tripId is required.");
  }

  // 1. Fetch all active expenses for this trip
  const expensesSnap = await db
    .collection("expenses")
    .where("tripId", "==", tripId)
    .where("deletedAt", "==", null)
    .get();

  const balanceCents = new Map<string, number>();

  expensesSnap.forEach((doc) => {
    const data = doc.data();
    const payerId = data.paidBy;
    const totalCents = Math.round(data.amount * 100);

    // Credit payer
    balanceCents.set(payerId, (balanceCents.get(payerId) || 0) + totalCents);

    // Debit participants
    if (data.shares && Object.keys(data.shares).length > 0) {
      for (const [memberId, shareAmount] of Object.entries(data.shares)) {
        const shareCents = Math.round((shareAmount as number) * 100);
        balanceCents.set(memberId, (balanceCents.get(memberId) || 0) - shareCents);
      }
    } else if (data.participants && data.participants.length > 0) {
      const count = data.participants.length;
      const baseCents = Math.floor(totalCents / count);
      const rem = totalCents % count;
      data.participants.forEach((memberId: string, idx: number) => {
        const debit = baseCents + (idx < rem ? 1 : 0);
        balanceCents.set(memberId, (balanceCents.get(memberId) || 0) - debit);
      });
    }
  });

  // Separate Debtors & Creditors
  const debtors: { userId: string; cents: number }[] = [];
  const creditors: { userId: string; cents: number }[] = [];

  for (const [userId, cents] of balanceCents.entries()) {
    if (cents < -1) {
      debtors.push({ userId, cents: -cents });
    } else if (cents > 1) {
      creditors.push({ userId, cents });
    }
  }

  debtors.sort((a, b) => b.cents - a.cents);
  creditors.sort((a, b) => b.cents - a.cents);

  const transactions: SettlementTransaction[] = [];
  let d = 0;
  let c = 0;

  while (d < debtors.length && c < creditors.length) {
    const debtor = debtors[d];
    const creditor = creditors[c];

    const settleCents = Math.min(debtor.cents, creditor.cents);
    if (settleCents > 0) {
      transactions.push({
        fromUser: debtor.userId,
        toUser: creditor.userId,
        amount: settleCents / 100,
        status: "pending"
      });

      debtor.cents -= settleCents;
      creditor.cents -= settleCents;
    }

    if (debtor.cents <= 1) d++;
    if (creditor.cents <= 1) c++;
  }

  return { success: true, transactions };
});
