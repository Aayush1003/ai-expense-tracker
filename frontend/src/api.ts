import type {
  Budget,
  Expense,
  HouseholdMember,
  HouseholdSummary,
  InsightsResponse,
  ParsedExpense,
  RecurringBill,
  SavingsGoal,
} from './types';

const BASE = '/api';

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options?.headers || {}) },
    ...options,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export const api = {
  getMembers: (householdId: number) =>
    request<HouseholdMember[]>(`/households/${householdId}/members`),

  getExpenses: (householdId: number, month?: string) =>
    request<Expense[]>(`/expenses?householdId=${householdId}${month ? `&month=${month}` : ''}`),

  createExpense: (payload: Omit<Expense, 'id' | 'aiCategorized' | 'aiConfidence'>) =>
    request<Expense>('/expenses', { method: 'POST', body: JSON.stringify(payload) }),

  deleteExpense: (id: number) =>
    request<void>(`/expenses/${id}`, { method: 'DELETE' }),

  getSummary: (householdId: number, month?: string) =>
    request<HouseholdSummary>(`/expenses/summary?householdId=${householdId}${month ? `&month=${month}` : ''}`),

  getBills: (householdId: number) =>
    request<RecurringBill[]>(`/recurring-bills?householdId=${householdId}`),

  createBill: (payload: Omit<RecurringBill, 'id'>) =>
    request<RecurringBill>('/recurring-bills', { method: 'POST', body: JSON.stringify(payload) }),

  getBudgets: (householdId: number, month?: string) =>
    request<Budget[]>(`/budgets?householdId=${householdId}${month ? `&month=${month}` : ''}`),

  upsertBudget: (payload: { householdId: number; category: string; monthYear?: string; monthlyLimit: number }) =>
    request<Budget>('/budgets', { method: 'POST', body: JSON.stringify(payload) }),

  getGoals: (householdId: number) =>
    request<SavingsGoal[]>(`/goals?householdId=${householdId}`),

  contributeGoal: (id: number, amount: number) =>
    request<SavingsGoal>(`/goals/${id}/contribute`, { method: 'PATCH', body: JSON.stringify({ amount }) }),

  parseExpenseText: (text: string) =>
    request<ParsedExpense>('/ai/parse', { method: 'POST', body: JSON.stringify({ text }) }),

  getInsights: (payload: {
    householdId: number;
    totalSpent: number;
    dayOfMonth: number;
    daysInMonth: number;
    spendByCategory: Record<string, number>;
    budgetByCategory: Record<string, number>;
  }) => request<InsightsResponse>('/ai/insights', { method: 'POST', body: JSON.stringify(payload) }),
};
