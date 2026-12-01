import { Expense, SimplifiedTransaction } from "@/types";

/**
 * Greedy Debt Simplification Algorithm (Web Implementation)
 * Aligned with Android SimplifyDebtsUseCase and Cloud Functions.
 */
export function simplifyDebts(
  members: Record<string, string>, // userId -> displayName
  expenses: Expense[],
  currency: string = "INR"
): SimplifiedTransaction[] {
  const balanceCents = new Map<string, number>();
  Object.keys(members).forEach((id) => balanceCents.set(id, 0));

  for (const exp of expenses) {
    const totalCents = Math.round(exp.amount * 100);
    // Credit payer
    balanceCents.set(exp.paidById, (balanceCents.get(exp.paidById) || 0) + totalCents);

    // Debit participants
    if (exp.shares && Object.keys(exp.shares).length > 0) {
      for (const [memberId, shareAmount] of Object.entries(exp.shares)) {
        const shareCents = Math.round(shareAmount * 100);
        balanceCents.set(memberId, (balanceCents.get(memberId) || 0) - shareCents);
      }
    } else if (exp.participantIds.length > 0) {
      const count = exp.participantIds.length;
      const baseCents = Math.floor(totalCents / count);
      const rem = totalCents % count;
      exp.participantIds.forEach((id, idx) => {
        const debit = baseCents + (idx < rem ? 1 : 0);
        balanceCents.set(id, (balanceCents.get(id) || 0) - debit);
      });
    }
  }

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

  const transactions: SimplifiedTransaction[] = [];
  let d = 0;
  let c = 0;

  while (d < debtors.length && c < creditors.length) {
    const debtor = debtors[d];
    const creditor = creditors[c];

    const settleCents = Math.min(debtor.cents, creditor.cents);
    if (settleCents > 0) {
      const amount = settleCents / 100;
      const debtorName = members[debtor.userId] || `Member ${debtor.userId.slice(0, 4)}`;
      const creditorName = members[creditor.userId] || `Member ${creditor.userId.slice(0, 4)}`;
      const upiUri = `upi://pay?pa=destiny.travel@upi&pn=${encodeURIComponent(creditorName)}&am=${amount}&cu=INR&tn=Destiny%20Settlement`;

      transactions.push({
        fromUserId: debtor.userId,
        fromUserName: debtorName,
        toUserId: creditor.userId,
        toUserName: creditorName,
        amount,
        currency,
        upiUri,
      });

      debtor.cents -= settleCents;
      creditor.cents -= settleCents;
    }

    if (debtor.cents <= 1) d++;
    if (creditor.cents <= 1) c++;
  }

  return transactions;
}
