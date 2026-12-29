export type ExpenseCategory =
  | 'GROCERIES'
  | 'UTILITIES'
  | 'RENT_MORTGAGE'
  | 'MAINTENANCE'
  | 'INTERNET_SUBSCRIPTIONS'
  | 'DINING'
  | 'HEALTHCARE'
  | 'TRANSPORT'
  | 'EDUCATION'
  | 'SHOPPING'
  | 'OTHER';

export interface Expense {
  id: number;
  householdId: number;
  paidByUserId: number;
  paidByName: string;
  title: string;
  merchant?: string;
  amount: number;
  category: ExpenseCategory;
  paymentMethod: string;
  expenseDate: string;
  recurring: boolean;
  notes?: string;
  aiCategorized: boolean;
  aiConfidence?: number;
}

export interface RecurringBill {
  id: number;
  householdId: number;
  title: string;
  category: ExpenseCategory;
  amount: number;
  dueDayOfMonth: number;
  paymentMethod: string;
  autoPay: boolean;
}

export interface MemberSplit {
  userId: number;
  memberName: string;
  totalPaid: number;
  fairShare: number;
  netBalance: number;
}

export interface HouseholdSummary {
  householdId: number;
  month: string;
  totalSpent: number;
  transactionCount: number;
  byCategory: Record<string, number>;
  memberSplits: MemberSplit[];
}

export interface Budget {
  id: number;
  householdId: number;
  category: string;
  monthYear: string;
  monthlyLimit: number;
}

export interface SavingsGoal {
  id: number;
  householdId: number;
  title: string;
  targetAmount: number;
  savedAmount: number;
  targetDate?: string;
}

export interface ParsedExpense {
  title: string;
  merchant?: string;
  amount: number;
  category: ExpenseCategory;
  paymentMethod: string;
  recurring: boolean;
  confidence: number;
  reasoning: string;
}

export interface InsightItem {
  severity: 'INFO' | 'WARNING' | 'ALERT' | 'TIP';
  title: string;
  message: string;
  category: string;
}

export interface InsightsResponse {
  projectedMonthEndSpend: number;
  dailyAverageSpend: number;
  healthScore: string;
  insights: InsightItem[];
}

export interface HouseholdMember {
  id: number;
  fullName: string;
  email: string;
  role: string;
  householdId: number;
  householdName: string;
  inviteCode: string;
  currency: string;
}
