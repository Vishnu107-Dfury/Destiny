export type SplitMode = "equal" | "percentage" | "exact" | "custom_shares";

export type ExpenseCategory =
  | "Food"
  | "Hotel"
  | "Transport"
  | "Petrol"
  | "Shopping"
  | "Entertainment"
  | "Tickets"
  | "Emergency"
  | "Other";

export interface Trip {
  id: string;
  name: string;
  destination: string;
  origin: string;
  startDate: string;
  endDate: string;
  budget: number;
  currency: string;
  category: string;
  inviteCode: string;
  ownerId: string;
  memberCount: number;
}

export interface Expense {
  id: string;
  tripId: string;
  title: string;
  amount: number;
  currency: string;
  category: ExpenseCategory;
  paidById: string;
  paidByName: string;
  date: string;
  splitMode: SplitMode;
  participantIds: string[];
  shares: Record<string, number>;
}

export interface Wallet {
  tripId: string;
  totalContributed: number;
  totalSpent: number;
  emergencyFund: number;
  reserveFund: number;
  currency: string;
}

export interface SimplifiedTransaction {
  fromUserId: string;
  fromUserName: string;
  toUserId: string;
  toUserName: string;
  amount: number;
  currency: string;
  upiUri: string;
}
