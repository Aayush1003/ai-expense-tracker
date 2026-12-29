import React, { useEffect, useMemo, useState } from 'react';
import {
  Sparkles,
  Home,
  Receipt,
  PiggyBank,
  Network,
  Plus,
  Trash2,
  AlertTriangle,
  CheckCircle2,
  TrendingUp,
  Users,
  CalendarClock,
} from 'lucide-react';
import { api } from './api';
import { ArchitectureView } from './components/ArchitectureView';
import type {
  Budget,
  Expense,
  ExpenseCategory,
  HouseholdMember,
  HouseholdSummary,
  InsightsResponse,
  ParsedExpense,
  RecurringBill,
  SavingsGoal,
} from './types';

const CATEGORIES: ExpenseCategory[] = [
  'GROCERIES',
  'UTILITIES',
  'RENT_MORTGAGE',
  'MAINTENANCE',
  'INTERNET_SUBSCRIPTIONS',
  'DINING',
  'HEALTHCARE',
  'TRANSPORT',
  'EDUCATION',
  'SHOPPING',
  'OTHER',
];

const HOUSEHOLD_ID = 1;

const formatINR = (val: number) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(val || 0);

export function App() {
  const [tab, setTab] = useState<'overview' | 'expenses' | 'budgets' | 'architecture'>('overview');
  const [members, setMembers] = useState<HouseholdMember[]>([]);
  const [activeMemberId, setActiveMemberId] = useState<number>(1);
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [summary, setSummary] = useState<HouseholdSummary | null>(null);
  const [bills, setBills] = useState<RecurringBill[]>([]);
  const [budgets, setBudgets] = useState<Budget[]>([]);
  const [goals, setGoals] = useState<SavingsGoal[]>([]);
  const [insights, setInsights] = useState<InsightsResponse | null>(null);
  const [backendError, setBackendError] = useState<string | null>(null);

  // AI Quick-Add state
  const [nlpText, setNlpText] = useState('');
  const [parsedPreview, setParsedPreview] = useState<ParsedExpense | null>(null);
  const [parsing, setParsing] = useState(false);

  // Manual expense form
  const [title, setTitle] = useState('');
  const [merchant, setMerchant] = useState('');
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState<ExpenseCategory | ''>('');
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [categoryFilter, setCategoryFilter] = useState<string>('ALL');

  // Budget form
  const [budgetCategory, setBudgetCategory] = useState<ExpenseCategory>('GROCERIES');
  const [budgetLimit, setBudgetLimit] = useState('8000');

  const currentMonth = new Date().toISOString().slice(0, 7);

  const activeMember = useMemo(
    () => members.find((m) => m.id === activeMemberId) || { id: 1, fullName: 'Aayush Sharma', householdName: 'Home Sweet Home' },
    [members, activeMemberId]
  );

  const loadAll = async () => {
    try {
      setBackendError(null);
      const [m, e, s, bl, bg, g] = await Promise.all([
        api.getMembers(HOUSEHOLD_ID),
        api.getExpenses(HOUSEHOLD_ID, currentMonth),
        api.getSummary(HOUSEHOLD_ID, currentMonth),
        api.getBills(HOUSEHOLD_ID),
        api.getBudgets(HOUSEHOLD_ID, currentMonth),
        api.getGoals(HOUSEHOLD_ID),
      ]);
      setMembers(m);
      setExpenses(e);
      setSummary(s);
      setBills(bl);
      setBudgets(bg);
      setGoals(g);

      const budgetMap: Record<string, number> = {};
      bg.forEach((b) => {
        budgetMap[b.category] = b.monthlyLimit;
      });
      const now = new Date();
      const daysInMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate();
      const aiRes = await api.getInsights({
        householdId: HOUSEHOLD_ID,
        totalSpent: s.totalSpent,
        dayOfMonth: now.getDate(),
        daysInMonth,
        spendByCategory: s.byCategory,
        budgetByCategory: budgetMap,
      });
      setInsights(aiRes);
    } catch (err) {
      setBackendError(
        err instanceof Error
          ? `Backend microservices not reachable (${err.message}). Start Eureka, Gateway, and services first.`
          : 'Backend unreachable'
      );
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleAiParse = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!nlpText.trim()) return;
    setParsing(true);
    try {
      const res = await api.parseExpenseText(nlpText);
      setParsedPreview(res);
    } finally {
      setParsing(false);
    }
  };

  const handleSaveParsed = async () => {
    if (!parsedPreview || parsedPreview.amount <= 0) return;
    await api.createExpense({
      householdId: HOUSEHOLD_ID,
      paidByUserId: activeMember.id,
      paidByName: activeMember.fullName,
      title: parsedPreview.title,
      merchant: parsedPreview.merchant,
      amount: parsedPreview.amount,
      category: parsedPreview.category,
      paymentMethod: parsedPreview.paymentMethod,
      expenseDate: new Date().toISOString().slice(0, 10),
      recurring: parsedPreview.recurring,
      notes: `AI parsed (${Math.round(parsedPreview.confidence * 100)}% confidence)`,
    });
    setNlpText('');
    setParsedPreview(null);
    await loadAll();
  };

  const handleManualAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !amount) return;
    await api.createExpense({
      householdId: HOUSEHOLD_ID,
      paidByUserId: activeMember.id,
      paidByName: activeMember.fullName,
      title: title.trim(),
      merchant: merchant.trim() || undefined,
      amount: Number(amount),
      category: (category || undefined) as ExpenseCategory,
      paymentMethod,
      expenseDate: new Date().toISOString().slice(0, 10),
      recurring: false,
    });
    setTitle('');
    setMerchant('');
    setAmount('');
    setCategory('');
    await loadAll();
  };

  const handleDeleteExpense = async (id: number) => {
    await api.deleteExpense(id);
    await loadAll();
  };

  const handleSaveBudget = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.upsertBudget({
      householdId: HOUSEHOLD_ID,
      category: budgetCategory,
      monthYear: currentMonth,
      monthlyLimit: Number(budgetLimit),
    });
    await loadAll();
  };

  const handleContributeGoal = async (goalId: number) => {
    await api.contributeGoal(goalId, 2500);
    await loadAll();
  };

  const totalBudget = budgets.reduce((acc, b) => acc + Number(b.monthlyLimit), 0);
  const filteredExpenses =
    categoryFilter === 'ALL' ? expenses : expenses.filter((e) => e.category === categoryFilter);

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand">
          <div className="brand-icon"><Home size={20} /></div>
          <div>
            <h1>HomeLedger AI</h1>
            <span className="muted">Spring Boot Microservices · Household Expense &amp; Budget Architect</span>
          </div>
        </div>

        <div className="topbar-actions">
          <label className="member-picker">
            <Users size={15} />
            <span>Acting as:</span>
            <select value={activeMemberId} onChange={(e) => setActiveMemberId(Number(e.target.value))}>
              {members.length > 0 ? (
                members.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.fullName} ({m.role})
                  </option>
                ))
              ) : (
                <option value={1}>Aayush Sharma (OWNER)</option>
              )}
            </select>
          </label>
        </div>
      </header>

      <nav className="nav-tabs">
        <button className={tab === 'overview' ? 'active' : ''} onClick={() => setTab('overview')}>
          <TrendingUp size={16} /> Overview &amp; AI Insights
        </button>
        <button className={tab === 'expenses' ? 'active' : ''} onClick={() => setTab('expenses')}>
          <Receipt size={16} /> Expenses &amp; Bills
        </button>
        <button className={tab === 'budgets' ? 'active' : ''} onClick={() => setTab('budgets')}>
          <PiggyBank size={16} /> Budgets &amp; Savings
        </button>
        <button className={tab === 'architecture' ? 'active' : ''} onClick={() => setTab('architecture')}>
          <Network size={16} /> Architecture &amp; Flow
        </button>
      </nav>

      {backendError && (
        <div className="alert-banner">
          <AlertTriangle size={18} />
          <span>{backendError}</span>
          <button className="btn-sm" onClick={loadAll}>Retry</button>
        </div>
      )}

      {tab === 'overview' && (
        <div className="stack">
          <section className="card ai-bar-card">
            <div className="icon-row">
              <Sparkles size={18} className="accent" />
              <h3>AI Natural-Language Quick Add (Local NLP Engine)</h3>
            </div>
            <form className="ai-form" onSubmit={handleAiParse}>
              <input
                type="text"
                placeholder='Try: "Paid 1450 for groceries and milk at DMart via UPI"'
                value={nlpText}
                onChange={(e) => setNlpText(e.target.value)}
              />
              <button type="submit" className="btn-primary" disabled={parsing}>
                {parsing ? 'Parsing...' : 'Parse with AI'}
              </button>
            </form>

            {parsedPreview && (
              <div className="parsed-preview">
                <div className="parsed-fields">
                  <span><strong>Amount:</strong> {formatINR(parsedPreview.amount)}</span>
                  <span><strong>Category:</strong> <span className="badge badge-info">{parsedPreview.category}</span></span>
                  <span><strong>Merchant:</strong> {parsedPreview.merchant || '—'}</span>
                  <span><strong>Method:</strong> {parsedPreview.paymentMethod}</span>
                  <span><strong>Confidence:</strong> {Math.round(parsedPreview.confidence * 100)}%</span>
                </div>
                <p className="muted">{parsedPreview.reasoning}</p>
                <div className="row-actions">
                  <button className="btn-primary" onClick={handleSaveParsed}>
                    <Plus size={15} /> Save Household Expense
                  </button>
                  <button className="btn-ghost" onClick={() => setParsedPreview(null)}>Cancel</button>
                </div>
              </div>
            )}
          </section>

          <section className="kpi-grid">
            <div className="card kpi">
              <span className="muted">This Month Spend ({currentMonth})</span>
              <strong>{formatINR(summary?.totalSpent || 0)}</strong>
              <span className="muted">{summary?.transactionCount || 0} transactions</span>
            </div>
            <div className="card kpi">
              <span className="muted">Monthly Budget Cap</span>
              <strong>{formatINR(totalBudget)}</strong>
              <span className="muted">
                {totalBudget > 0
                  ? `${Math.round(((summary?.totalSpent || 0) / totalBudget) * 100)}% utilized`
                  : 'No budgets set'}
              </span>
            </div>
            <div className="card kpi">
              <span className="muted">AI Projected Month-End</span>
              <strong>{formatINR(insights?.projectedMonthEndSpend || 0)}</strong>
              <span className="muted">Daily avg: {formatINR(insights?.dailyAverageSpend || 0)}</span>
            </div>
            <div className="card kpi">
              <span className="muted">Household Health</span>
              <strong className="accent">{insights?.healthScore || 'EXCELLENT'}</strong>
              <span className="muted">Active recurring bills: {bills.length}</span>
            </div>
          </section>

          <div className="grid-2">
            <section className="card">
              <h3>AI Household Insights &amp; Alerts</h3>
              <div className="insight-list">
                {(insights?.insights || []).map((item, i) => (
                  <div key={i} className={`insight-item severity-${item.severity.toLowerCase()}`}>
                    <div className="icon-row">
                      {item.severity === 'ALERT' || item.severity === 'WARNING' ? (
                        <AlertTriangle size={16} />
                      ) : (
                        <CheckCircle2 size={16} />
                      )}
                      <strong>{item.title}</strong>
                      <span className="badge">{item.category}</span>
                    </div>
                    <p>{item.message}</p>
                  </div>
                ))}
              </div>
            </section>

            <section className="card">
              <h3>Household Member Fair-Share Split</h3>
              <div className="split-list">
                {(summary?.memberSplits || []).map((sp) => (
                  <div key={sp.userId} className="split-row">
                    <div>
                      <strong>{sp.memberName}</strong>
                      <div className="muted">Paid {formatINR(sp.totalPaid)} · Fair share {formatINR(sp.fairShare)}</div>
                    </div>
                    <span className={sp.netBalance >= 0 ? 'pos' : 'neg'}>
                      {sp.netBalance >= 0 ? `+${formatINR(sp.netBalance)} owed` : `${formatINR(sp.netBalance)} owes`}
                    </span>
                  </div>
                ))}
              </div>
            </section>
          </div>
        </div>
      )}

      {tab === 'expenses' && (
        <div className="stack">
          <section className="card">
            <h3>Add Expense (Leave Category Blank for AI Auto-Categorization)</h3>
            <form className="grid-form" onSubmit={handleManualAdd}>
              <input placeholder="Title (e.g. Electricity Bill)" value={title} onChange={(e) => setTitle(e.target.value)} required />
              <input placeholder="Merchant (e.g. BESCOM)" value={merchant} onChange={(e) => setMerchant(e.target.value)} />
              <input type="number" step="0.01" placeholder="Amount (INR)" value={amount} onChange={(e) => setAmount(e.target.value)} required />
              <select value={category} onChange={(e) => setCategory(e.target.value as ExpenseCategory | '')}>
                <option value="">✨ Auto-Detect with AI</option>
                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
              <select value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                <option value="UPI">UPI</option>
                <option value="CARD">Card</option>
                <option value="BANK_TRANSFER">Bank Transfer</option>
                <option value="CASH">Cash</option>
              </select>
              <button type="submit" className="btn-primary"><Plus size={15} /> Add Expense</button>
            </form>
          </section>

          <section className="card">
            <div className="card-header">
              <h3>Household Transactions ({filteredExpenses.length})</h3>
              <select value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
                <option value="ALL">All Categories</option>
                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Title / Merchant</th>
                    <th>Category</th>
                    <th>Paid By</th>
                    <th>Method</th>
                    <th>Amount</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {filteredExpenses.map((ex) => (
                    <tr key={ex.id}>
                      <td>{ex.expenseDate}</td>
                      <td>
                        <strong>{ex.title}</strong>
                        {ex.merchant && <div className="muted">{ex.merchant}</div>}
                      </td>
                      <td>
                        <span className="badge">{ex.category}</span>
                        {ex.aiCategorized && <span className="ai-tag">AI</span>}
                      </td>
                      <td>{ex.paidByName}</td>
                      <td>{ex.paymentMethod}</td>
                      <td><strong>{formatINR(ex.amount)}</strong></td>
                      <td>
                        <button className="btn-icon" onClick={() => handleDeleteExpense(ex.id)} title="Delete">
                          <Trash2 size={15} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <section className="card">
            <div className="icon-row"><CalendarClock size={18} className="accent" /><h3>Monthly Recurring Household Bills</h3></div>
            <div className="bills-grid">
              {bills.map((b) => (
                <div key={b.id} className="bill-card">
                  <div className="bill-top">
                    <strong>{b.title}</strong>
                    <span className="badge">{b.category}</span>
                  </div>
                  <div className="bill-amt">{formatINR(b.amount)}</div>
                  <div className="muted">Due day {b.dueDayOfMonth} · {b.paymentMethod} {b.autoPay ? '· AutoPay' : ''}</div>
                </div>
              ))}
            </div>
          </section>
        </div>
      )}

      {tab === 'budgets' && (
        <div className="stack">
          <section className="card">
            <h3>Set Monthly Category Budget</h3>
            <form className="grid-form" onSubmit={handleSaveBudget}>
              <select value={budgetCategory} onChange={(e) => setBudgetCategory(e.target.value as ExpenseCategory)}>
                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
              <input type="number" value={budgetLimit} onChange={(e) => setBudgetLimit(e.target.value)} required />
              <button type="submit" className="btn-primary">Save Budget Cap</button>
            </form>
          </section>

          <section className="card">
            <h3>Category Budget Progress ({currentMonth})</h3>
            <div className="budget-bars">
              {budgets.map((b) => {
                const spent = summary?.byCategory?.[b.category] || 0;
                const pct = Math.min(100, Math.round((spent / b.monthlyLimit) * 100));
                const over = spent > b.monthlyLimit;
                return (
                  <div key={b.id} className="budget-row">
                    <div className="budget-label">
                      <strong>{b.category}</strong>
                      <span>{formatINR(spent)} / {formatINR(b.monthlyLimit)} ({Math.round((spent / b.monthlyLimit) * 100)}%)</span>
                    </div>
                    <div className="progress-track">
                      <div className={`progress-fill ${over ? 'over' : pct >= 80 ? 'warn' : ''}`} style={{ width: `${pct}%` }} />
                    </div>
                  </div>
                );
              })}
            </div>
          </section>

          <section className="card">
            <h3>Household Savings Goals</h3>
            <div className="grid-2">
              {goals.map((g) => {
                const pct = Math.min(100, Math.round((g.savedAmount / g.targetAmount) * 100));
                return (
                  <div key={g.id} className="goal-card">
                    <div className="budget-label">
                      <strong>{g.title}</strong>
                      <span>{pct}%</span>
                    </div>
                    <div className="muted">{formatINR(g.savedAmount)} of {formatINR(g.targetAmount)}</div>
                    <div className="progress-track">
                      <div className="progress-fill" style={{ width: `${pct}%` }} />
                    </div>
                    <button className="btn-sm" onClick={() => handleContributeGoal(g.id)}>+ Add ₹2,500</button>
                  </div>
                );
              })}
            </div>
          </section>
        </div>
      )}

      {tab === 'architecture' && <ArchitectureView />}
    </div>
  );
}

export default App;
