import React, { useState, useEffect } from 'react';
import {
  Wallet,
  Plus,
  TrendingUp,
  CreditCard,
  Bell,
  LogOut,
  Search,
  Trash2,
  Sun,
  Moon,
  PiggyBank,
  Sparkles,
  Pencil
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell
} from 'recharts';
import { api, saveAuthSession, clearAuthSession, TOKEN_KEY, USER_KEY } from './api/client';
import { AuthView } from './components/AuthView';
import { ReportsView } from './components/ReportsView';
import { CsvImportModal } from './components/CsvImportModal';
import { RecurringView } from './components/RecurringView';
import { CategoriesView } from './components/CategoriesView';
import { GoalContributeModal } from './components/GoalContributeModal';
import { formatCurrency, getCurrentYearMonth, getMonthLabel, SUPPORTED_CURRENCIES, getCurrencySymbol } from './utils/format';
import { suggestCategoryId } from './utils/autoCategorize';
import {
  User,
  Account,
  Category,
  Transaction,
  DashboardSummary,
  CashFlowData,
  CategorySpending,
  HealthScore,
  BudgetStatus,
  SavingsGoal,
  NotificationItem,
  RecurringTransaction
} from './types';

export default function App() {
  // Auth state
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState<User | null>(() => {
    const saved = localStorage.getItem(USER_KEY);
    return saved ? JSON.parse(saved) : null;
  });

  // Navigation tab
  const [activeTab, setActiveTab] = useState<'dashboard' | 'accounts' | 'transactions' | 'budgets' | 'recurring' | 'categories' | 'reports'>('dashboard');

  // Theme & Currency preferences
  const [theme, setTheme] = useState<'dark' | 'light'>(() =>
    (localStorage.getItem('fintrack_theme') as 'dark' | 'light') || 'dark'
  );
  const [currency, setCurrency] = useState<string>(() =>
    localStorage.getItem('fintrack_currency') || 'USD'
  );
  const [cashFlowMonths, setCashFlowMonths] = useState<3 | 6 | 12>(6);
  const [chartType, setChartType] = useState<'bar' | 'line'>('bar');

  // Auth modal
  const [authMode, setAuthMode] = useState<'login' | 'register'>('login');
  const [loginEmail, setLoginEmail] = useState('roshan@example.com');
  const [loginPassword, setLoginPassword] = useState('Password123!');
  const [regFullName, setRegFullName] = useState('Roshan Kumar');
  const [regEmail, setRegEmail] = useState('roshan@example.com');
  const [regPassword, setRegPassword] = useState('Password123!');
  const [authError, setAuthError] = useState('');
  const [authLoading, setAuthLoading] = useState(false);

  // App Data
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [cashFlow, setCashFlow] = useState<CashFlowData[]>([]);
  const [categorySpending, setCategorySpending] = useState<CategorySpending[]>([]);
  const [healthScore, setHealthScore] = useState<HealthScore | null>(null);
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [budgets, setBudgets] = useState<BudgetStatus[]>([]);
  const [goals, setGoals] = useState<SavingsGoal[]>([]);
  const [recurring, setRecurring] = useState<RecurringTransaction[]>([]);
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  // Modals
  const [showTxModal, setShowTxModal] = useState(false);
  const [editingTxId, setEditingTxId] = useState<string | null>(null);
  const [autoSuggestedCat, setAutoSuggestedCat] = useState(false);
  const [showAccountModal, setShowAccountModal] = useState(false);
  const [showBudgetModal, setShowBudgetModal] = useState(false);
  const [showGoalModal, setShowGoalModal] = useState(false);
  const [contributingGoal, setContributingGoal] = useState<SavingsGoal | null>(null);
  const [showCsvImportModal, setShowCsvImportModal] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [txFilter, setTxFilter] = useState<string>('ALL');
  const [txSearch, setTxSearch] = useState<string>('');

  // Transaction form state
  const [txAccountId, setTxAccountId] = useState('');
  const [txCategoryId, setTxCategoryId] = useState('');
  const [txType, setTxType] = useState<'INCOME' | 'EXPENSE' | 'TRANSFER'>('EXPENSE');
  const [txDestAccountId, setTxDestAccountId] = useState('');
  const [txAmount, setTxAmount] = useState('');
  const [txDescription, setTxDescription] = useState('');

  // Account form state
  const [newAccName, setNewAccName] = useState('');
  const [newAccType, setNewAccType] = useState<Account['accountType']>('BANK');
  const [newAccBalance, setNewAccBalance] = useState('1000.00');
  const [newAccInstitution, setNewAccInstitution] = useState('');

  // Budget form state
  const [budgetCategoryId, setBudgetCategoryId] = useState('');
  const [budgetLimit, setBudgetLimit] = useState('500.00');

  // Goal form state
  const [goalName, setGoalName] = useState('');
  const [goalTarget, setGoalTarget] = useState('5000.00');
  const [goalDate, setGoalDate] = useState(() => {
    const d = new Date();
    d.setMonth(d.getMonth() + 6);
    return d.toISOString().split('T')[0];
  });

  // Fetch all user data
  const loadData = async () => {
    if (!token) return;
    try {
      const { year, month } = getCurrentYearMonth();
      const [
        dashRes,
        cfRes,
        csRes,
        hsRes,
        accRes,
        catRes,
        txRes,
        bgRes,
        goalsRes,
        recurringRes,
        notifCountRes,
        notifRes
      ] = await Promise.allSettled([
        api.get('/analytics/dashboard'),
        api.get(`/analytics/cash-flow?months=${cashFlowMonths}`),
        api.get('/analytics/category-spending'),
        api.get('/analytics/health-score'),
        api.get('/accounts'),
        api.get('/categories'),
        api.get('/transactions?page=0&size=100'),
        api.get(`/budgets?year=${year}&month=${month}`),
        api.get('/goals'),
        api.get('/recurring'),
        api.get('/notifications/unread-count'),
        api.get('/notifications?page=0&size=10')
      ]);

      if (dashRes.status === 'fulfilled') setSummary(dashRes.value.data.data);
      if (cfRes.status === 'fulfilled') setCashFlow(cfRes.value.data.data || []);
      if (csRes.status === 'fulfilled') setCategorySpending(csRes.value.data.data || []);
      if (hsRes.status === 'fulfilled') setHealthScore(hsRes.value.data.data);
      if (accRes.status === 'fulfilled') setAccounts(accRes.value.data.data || []);
      if (catRes.status === 'fulfilled') setCategories(catRes.value.data.data || []);
      if (txRes.status === 'fulfilled') setTransactions(txRes.value.data.data?.content || []);
      if (bgRes.status === 'fulfilled') setBudgets(bgRes.value.data.data || []);
      if (goalsRes.status === 'fulfilled') setGoals(goalsRes.value.data.data || []);
      if (recurringRes.status === 'fulfilled') setRecurring(recurringRes.value.data.data || []);
      if (notifCountRes.status === 'fulfilled') setUnreadCount(notifCountRes.value.data.data?.unreadCount || 0);
      if (notifRes.status === 'fulfilled') setNotifications(notifRes.value.data.data?.content || []);
    } catch (e) {
      console.error('Error fetching data:', e);
    }
  };

  useEffect(() => {
    const onAuthLogout = () => {
      setToken(null);
      setUser(null);
    };
    window.addEventListener('auth-logout', onAuthLogout);
    return () => window.removeEventListener('auth-logout', onAuthLogout);
  }, []);

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem('fintrack_theme', theme);
  }, [theme]);

  useEffect(() => {
    localStorage.setItem('fintrack_currency', currency);
  }, [currency]);

  useEffect(() => {
    if (token) {
      loadData();
    }
  }, [token, cashFlowMonths]);

  // Auth Handlers
  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setAuthLoading(true);
    setAuthError('');
    try {
      const res = await api.post('/auth/login', {
        email: loginEmail,
        password: loginPassword
      });
      const { accessToken, refreshToken, user: loggedUser } = res.data.data;
      saveAuthSession(accessToken, refreshToken, loggedUser);
      setToken(accessToken);
      setUser(loggedUser);
    } catch (err: any) {
      setAuthError(err.response?.data?.message || 'Login failed. Please verify credentials.');
    } finally {
      setAuthLoading(false);
    }
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setAuthLoading(true);
    setAuthError('');
    try {
      const res = await api.post('/auth/register', {
        fullName: regFullName,
        email: regEmail,
        password: regPassword,
        currency: 'USD'
      });
      const { accessToken, refreshToken, user: newUser } = res.data.data;
      saveAuthSession(accessToken, refreshToken, newUser);
      setToken(accessToken);
      setUser(newUser);
    } catch (err: any) {
      setAuthError(err.response?.data?.message || 'Registration failed. Try a different email.');
    } finally {
      setAuthLoading(false);
    }
  };

  const handleLogout = async () => {
    const refreshToken = localStorage.getItem('fintrack_refresh_token');
    try {
      if (token) {
        await api.post(`/auth/logout${refreshToken ? `?refreshToken=${encodeURIComponent(refreshToken)}` : ''}`);
      }
    } catch {
      // ignore logout network errors and clear session locally
    }
    clearAuthSession();
    setToken(null);
    setUser(null);
  };

  // Transaction submission (create or edit)
  const handleCreateTransaction = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!txAccountId || !txAmount) return;
    const payload = {
      accountId: txAccountId,
      categoryId: txType !== 'TRANSFER' ? txCategoryId || undefined : undefined,
      targetAccountId: txType === 'TRANSFER' ? txDestAccountId || undefined : undefined,
      type: txType,
      amount: parseFloat(txAmount),
      transactionDate: new Date().toISOString(),
      description: txDescription || `${txType} transaction`
    };
    try {
      if (editingTxId) {
        await api.put(`/transactions/${editingTxId}`, payload);
      } else {
        await api.post('/transactions', payload);
      }
      setShowTxModal(false);
      setEditingTxId(null);
      setAutoSuggestedCat(false);
      setTxAmount('');
      setTxDescription('');
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error recording transaction');
    }
  };

  const handleEditTransaction = (tx: Transaction) => {
    setEditingTxId(tx.id);
    setTxType(tx.type);
    setTxAccountId(tx.accountId);
    setTxCategoryId(tx.categoryId || '');
    setTxDestAccountId(tx.targetAccountId || '');
    setTxAmount(String(tx.amount));
    setTxDescription(tx.description);
    setAutoSuggestedCat(false);
    setShowTxModal(true);
  };

  const handleDeleteTransaction = async (id: string) => {
    if (!confirm('Delete this transaction and reconcile account balance?')) return;
    try {
      await api.delete(`/transactions/${id}`);
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error deleting transaction');
    }
  };

  const handleDeleteAccount = async (id: string) => {
    if (!confirm('Delete this account and its balance record?')) return;
    try {
      await api.delete(`/accounts/${id}`);
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error deleting account');
    }
  };

  const handleDeleteBudget = async (id: string) => {
    if (!confirm('Delete this budget?')) return;
    try {
      await api.delete(`/budgets/${id}`);
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error deleting budget');
    }
  };

  const handleDeleteGoal = async (id: string) => {
    if (!confirm('Delete this savings goal?')) return;
    try {
      await api.delete(`/goals/${id}`);
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error deleting goal');
    }
  };

  // Account creation
  const handleCreateAccount = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newAccName) return;
    try {
      await api.post('/accounts', {
        name: newAccName,
        accountType: newAccType,
        currency: 'USD',
        initialBalance: parseFloat(newAccBalance) || 0,
        institutionName: newAccInstitution || undefined
      });
      setShowAccountModal(false);
      setNewAccName('');
      setNewAccInstitution('');
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error creating account');
    }
  };

  // Budget creation
  const handleCreateBudget = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!budgetCategoryId) return;
    try {
      const { year, month } = getCurrentYearMonth();
      await api.post('/budgets', {
        categoryId: budgetCategoryId,
        amount: parseFloat(budgetLimit),
        periodYear: year,
        periodMonth: month,
        alertThresholdPercentage: 80
      });
      setShowBudgetModal(false);
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error setting budget');
    }
  };

  // Goal creation
  const handleCreateGoal = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!goalName) return;
    try {
      await api.post('/goals', {
        name: goalName,
        targetAmount: parseFloat(goalTarget),
        targetDate: goalDate
      });
      setShowGoalModal(false);
      setGoalName('');
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error creating savings goal');
    }
  };

  // Direct export triggers
  const downloadReport = async (endpoint: string, filename: string) => {
    try {
      const response = await api.get(endpoint, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', filename);
      document.body.appendChild(link);
      link.click();
      link.parentNode?.removeChild(link);
    } catch (e) {
      alert('Failed to generate export file.');
    }
  };

  // Currency Formatter
  const fmt = (n?: number) => formatCurrency(n, currency || user?.currency || 'USD');

  // Filtered transactions list
  const filteredTransactions = transactions.filter((t) => {
    const matchesType = txFilter === 'ALL' || t.type === txFilter;
    const matchesSearch =
      !txSearch ||
      t.description.toLowerCase().includes(txSearch.toLowerCase()) ||
      (t.categoryName && t.categoryName.toLowerCase().includes(txSearch.toLowerCase()));
    return matchesType && matchesSearch;
  });

  // If not authenticated, show modern login/register/forgot-password screen
  if (!token) {
    return (
      <AuthView
        authMode={authMode}
        setAuthMode={setAuthMode}
        loginEmail={loginEmail}
        setLoginEmail={setLoginEmail}
        loginPassword={loginPassword}
        setLoginPassword={setLoginPassword}
        regFullName={regFullName}
        setRegFullName={setRegFullName}
        regEmail={regEmail}
        setRegEmail={setRegEmail}
        regPassword={regPassword}
        setRegPassword={setRegPassword}
        authError={authError}
        setAuthError={setAuthError}
        authLoading={authLoading}
        onLogin={handleLogin}
        onRegister={handleRegister}
      />
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col font-sans">
      {/* Top Header */}
      <header className="sticky top-0 z-30 bg-slate-900/80 border-b border-slate-800 backdrop-blur-md px-4 lg:px-8 py-3.5">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-gradient-to-tr from-brand-600 to-emerald-400 rounded-xl shadow-md">
              <Wallet className="w-5 h-5 text-slate-950" />
            </div>
            <div>
              <span className="font-extrabold text-xl tracking-tight text-white">
                Fin<span className="text-brand-400">Track</span>
              </span>
              <span className="ml-2 px-2 py-0.5 text-[10px] uppercase font-bold tracking-wider rounded-md bg-brand-500/10 text-brand-400 border border-brand-500/20">
                PROD
              </span>
            </div>
          </div>

          {/* Navigation tabs */}
          <nav className="hidden lg:flex items-center gap-1 bg-slate-950/60 p-1 rounded-xl border border-slate-800">
            {(['dashboard', 'accounts', 'transactions', 'budgets', 'recurring', 'categories', 'reports'] as const).map((tab) => (
              <button
                key={tab}
                onClick={() => setActiveTab(tab)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold capitalize transition-all ${
                  activeTab === tab
                    ? 'bg-slate-800 text-brand-400 shadow-sm'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                {tab === 'budgets' ? 'Budgets & Goals' : tab}
              </button>
            ))}
          </nav>

          {/* Currency, Theme, User & Notifications Action */}
          <div className="flex items-center gap-2">
            <select
              value={currency}
              onChange={(e) => setCurrency(e.target.value)}
              title="Display Currency"
              className="px-2 py-1.5 rounded-xl bg-slate-800 border border-slate-700 text-[11px] font-bold text-slate-200 focus:outline-none"
            >
              {SUPPORTED_CURRENCIES.map((c) => (
                <option key={c.code} value={c.code}>{c.label}</option>
              ))}
            </select>
            <button
              onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}
              title={theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
              className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 transition-colors"
            >
              {theme === 'dark' ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>
            <button
              onClick={() => setShowNotifications(!showNotifications)}
              className="relative p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 transition-colors"
            >
              <Bell className="w-4 h-4" />
              {unreadCount > 0 && (
                <span className="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-red-500 text-[10px] font-bold text-white flex items-center justify-center">
                  {unreadCount}
                </span>
              )}
            </button>

            <div className="flex items-center gap-2.5 pl-2 border-l border-slate-800">
              <div className="w-8 h-8 rounded-xl bg-brand-500/10 border border-brand-500/30 flex items-center justify-center text-brand-400 font-bold text-xs">
                {user?.fullName?.charAt(0) || 'U'}
              </div>
              <div className="hidden sm:block text-left text-xs">
                <div className="font-semibold text-white truncate max-w-[120px]">{user?.fullName}</div>
                <div className="text-[10px] text-slate-400">{currency}</div>
              </div>
              <button
                onClick={handleLogout}
                title="Log Out"
                className="p-1.5 rounded-lg text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition-colors"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
        {/* Mobile scrollable nav */}
        <div className="flex lg:hidden gap-1.5 overflow-x-auto pt-2.5 pb-0.5 max-w-7xl mx-auto">
          {(['dashboard', 'accounts', 'transactions', 'budgets', 'recurring', 'categories', 'reports'] as const).map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-3 py-1 rounded-lg text-[11px] font-semibold capitalize whitespace-nowrap ${
                activeTab === tab
                  ? 'bg-brand-600 text-white'
                  : 'bg-slate-800 text-slate-400'
              }`}
            >
              {tab === 'budgets' ? 'Budgets' : tab}
            </button>
          ))}
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 max-w-7xl w-full mx-auto p-4 sm:p-6 lg:p-8 space-y-6">
        {/* Quick Action Banner */}
        <div className="flex flex-wrap items-center justify-between gap-4 bg-gradient-to-r from-slate-900 via-slate-900 to-slate-950 p-4 sm:p-6 rounded-2xl border border-slate-800">
          <div>
            <h2 className="text-lg sm:text-xl font-bold text-white">
              Welcome back, {user?.fullName?.split(' ')[0]} 👋
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Multi-tenant double-entry ledger & real-time financial tracking active.
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => {
                if (accounts.length > 0) setTxAccountId(accounts[0].id);
                if (categories.length > 0) setTxCategoryId(categories[0].id);
                setShowTxModal(true);
              }}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs transition-all shadow-md shadow-brand-500/20"
            >
              <Plus className="w-4 h-4" /> Record Transaction
            </button>
            <button
              onClick={() => setShowAccountModal(true)}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-xs border border-slate-700 transition-all"
            >
              <CreditCard className="w-4 h-4" /> New Account
            </button>
          </div>
        </div>

        {/* TAB 1: EXECUTIVE DASHBOARD */}
        {activeTab === 'dashboard' && (
          <div className="space-y-6">
            {/* Top 4 KPI Metrics Cards */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              <div className="p-5 rounded-2xl bg-slate-900 border border-slate-800/80 shadow-sm relative overflow-hidden">
                <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Net Worth</div>
                <div className="text-2xl font-black text-white mt-2">{fmt(summary?.netWorth)}</div>
                <div className="flex items-center gap-1.5 text-xs text-emerald-400 font-medium mt-2">
                  <TrendingUp className="w-3.5 h-3.5" /> Total Balance
                </div>
              </div>

              <div className="p-5 rounded-2xl bg-slate-900 border border-slate-800/80 shadow-sm">
                <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Assets</div>
                <div className="text-2xl font-black text-emerald-400 mt-2">{fmt(summary?.totalAssets)}</div>
                <div className="text-xs text-slate-400 mt-2 font-medium">Checking, Savings & Cash</div>
              </div>

              <div className="p-5 rounded-2xl bg-slate-900 border border-slate-800/80 shadow-sm">
                <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Liabilities</div>
                <div className="text-2xl font-black text-red-400 mt-2">{fmt(summary?.totalLiabilities)}</div>
                <div className="text-xs text-slate-400 mt-2 font-medium">Credit cards & debt</div>
              </div>

              <div className="p-5 rounded-2xl bg-slate-900 border border-slate-800/80 shadow-sm">
                <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Savings Rate</div>
                <div className="text-2xl font-black text-brand-400 mt-2">
                  {summary?.savingsRate ? `${summary.savingsRate.toFixed(1)}%` : '0.0%'}
                </div>
                <div className="text-xs text-slate-400 mt-2 font-medium">Income saved this month</div>
              </div>
            </div>

            {/* Financial Health Score & Cash Flow Chart */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              {/* Financial Health Score (1 col) */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between">
                    <h3 className="font-bold text-sm text-white">Financial Health Score</h3>
                    <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase tracking-wider ${
                      healthScore?.rating === 'EXCELLENT' ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' :
                      healthScore?.rating === 'GOOD' ? 'bg-brand-500/10 text-brand-400 border border-brand-500/20' :
                      'bg-amber-500/10 text-amber-400 border border-amber-500/20'
                    }`}>
                      {healthScore?.rating || 'CALCULATING'}
                    </span>
                  </div>

                  <div className="my-6 text-center">
                    <div className="text-5xl font-black text-white">
                      {healthScore?.overallScore ?? 0}
                      <span className="text-slate-500 text-2xl font-bold">/100</span>
                    </div>
                    <p className="text-xs text-slate-400 mt-1">Multi-factor algorithmic score</p>
                  </div>

                  {/* 4 Pillars */}
                  <div className="space-y-3 text-xs">
                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Savings Rate Score</span>
                        <span>{healthScore?.savingsRateScore ?? 0}/30</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-brand-400 h-full rounded-full" style={{ width: `${((healthScore?.savingsRateScore ?? 0)/30)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Debt-to-Asset Score</span>
                        <span>{healthScore?.debtToAssetScore ?? 0}/25</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-blue-400 h-full rounded-full" style={{ width: `${((healthScore?.debtToAssetScore ?? 0)/25)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Budget Adherence</span>
                        <span>{healthScore?.budgetAdherenceScore ?? 0}/25</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-emerald-400 h-full rounded-full" style={{ width: `${((healthScore?.budgetAdherenceScore ?? 0)/25)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Emergency Fund</span>
                        <span>{healthScore?.emergencyFundScore ?? 0}/20</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-purple-400 h-full rounded-full" style={{ width: `${((healthScore?.emergencyFundScore ?? 0)/20)*100}%` }}></div>
                      </div>
                    </div>
                  </div>
                </div>

                <div className="mt-4 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80 text-xs text-slate-400">
                  <div className="font-semibold text-slate-200 mb-1">💡 Key Recommendation:</div>
                  {healthScore?.recommendations?.[0] || 'Maintain healthy emergency savings and keep discretionary spending under 80% of budget limits.'}
                </div>
              </div>

              {/* Cash Flow Bar / Line Trend Chart (2 cols) */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 lg:col-span-2">
                <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
                  <div>
                    <h3 className="font-bold text-sm text-white">Cash Flow Breakdown</h3>
                    <p className="text-xs text-slate-400">Monthly Income vs. Expenses & Net Savings</p>
                  </div>
                  <div className="flex items-center gap-1.5">
                    {([3, 6, 12] as const).map((m) => (
                      <button
                        key={m}
                        onClick={() => setCashFlowMonths(m)}
                        className={`px-2.5 py-1 rounded-lg text-[10px] font-bold ${
                          cashFlowMonths === m ? 'bg-brand-600 text-white' : 'bg-slate-800 text-slate-400 hover:text-white'
                        }`}
                      >
                        {m}M
                      </button>
                    ))}
                    <button
                      onClick={() => setChartType(chartType === 'bar' ? 'line' : 'bar')}
                      className="px-2.5 py-1 rounded-lg text-[10px] font-bold bg-slate-800 text-slate-300 hover:text-white"
                    >
                      {chartType === 'bar' ? 'Trend Line' : 'Bar View'}
                    </button>
                  </div>
                </div>
                <div className="h-64 w-full">
                  {cashFlow.length > 0 ? (
                    <ResponsiveContainer width="100%" height="100%">
                      {chartType === 'bar' ? (
                        <BarChart data={cashFlow}>
                          <XAxis dataKey="period" stroke="#64748b" fontSize={11} />
                          <YAxis stroke="#64748b" fontSize={11} tickFormatter={(v) => `${getCurrencySymbol(currency)}${v}`} />
                          <Tooltip
                            contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '8px' }}
                            itemStyle={{ fontSize: '12px' }}
                            formatter={(value: any) => fmt(value)}
                          />
                          <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
                          <Bar dataKey="income" name="Income" fill="#22c55e" radius={[4, 4, 0, 0]} />
                          <Bar dataKey="expense" name="Expenses" fill="#ef4444" radius={[4, 4, 0, 0]} />
                        </BarChart>
                      ) : (
                        <LineChart data={cashFlow}>
                          <XAxis dataKey="period" stroke="#64748b" fontSize={11} />
                          <YAxis stroke="#64748b" fontSize={11} tickFormatter={(v) => `${getCurrencySymbol(currency)}${v}`} />
                          <Tooltip
                            contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '8px' }}
                            itemStyle={{ fontSize: '12px' }}
                            formatter={(value: any) => fmt(value)}
                          />
                          <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
                          <Line type="monotone" dataKey="income" name="Income" stroke="#22c55e" strokeWidth={2.5} dot={{ r: 3 }} />
                          <Line type="monotone" dataKey="expense" name="Expenses" stroke="#ef4444" strokeWidth={2.5} dot={{ r: 3 }} />
                          <Line type="monotone" dataKey="netSavings" name="Net Savings" stroke="#38bdf8" strokeWidth={2.5} dot={{ r: 3 }} />
                        </LineChart>
                      )}
                    </ResponsiveContainer>
                  ) : (
                    <div className="h-full flex items-center justify-center text-slate-500 text-xs">
                      No cash flow data recorded yet. Record your first transaction!
                    </div>
                  )}
                </div>
              </div>
            </div>

            {/* Category Expenses & Recent Transactions */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              {/* Category Spending Pie Chart (1 col) */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800">
                <h3 className="font-bold text-sm text-white mb-1">Expense Breakdown</h3>
                <p className="text-xs text-slate-400 mb-4">Distribution by Category</p>
                <div className="h-56 w-full">
                  {categorySpending.length > 0 ? (
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={categorySpending}
                          dataKey="amount"
                          nameKey="categoryName"
                          cx="50%"
                          cy="50%"
                          innerRadius={45}
                          outerRadius={75}
                          paddingAngle={3}
                        >
                          {categorySpending.map((entry, index) => (
                            <Cell key={`cell-${index}`} fill={entry.colorHex || '#64748B'} />
                          ))}
                        </Pie>
                        <Tooltip
                          contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '8px' }}
                          formatter={(val: any) => fmt(val)}
                        />
                      </PieChart>
                    </ResponsiveContainer>
                  ) : (
                    <div className="h-full flex items-center justify-center text-slate-500 text-xs">
                      No expenses logged this month.
                    </div>
                  )}
                </div>
                {/* Category legend */}
                <div className="space-y-1.5 mt-2 max-h-36 overflow-y-auto">
                  {categorySpending.slice(0, 5).map((cs) => (
                    <div key={cs.categoryId} className="flex items-center justify-between text-xs text-slate-300">
                      <div className="flex items-center gap-2">
                        <span className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: cs.colorHex }}></span>
                        <span className="truncate max-w-[120px]">{cs.categoryName}</span>
                      </div>
                      <span className="font-semibold">{Number(cs.percentageOfTotal || 0).toFixed(1)}%</span>
                    </div>
                  ))}
                </div>
              </div>

              {/* Recent Transactions Table (2 cols) */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 lg:col-span-2">
                <div className="flex items-center justify-between mb-4">
                  <div>
                    <h3 className="font-bold text-sm text-white">Recent Transactions</h3>
                    <p className="text-xs text-slate-400">Double-entry ledger audit log</p>
                  </div>
                  <button
                    onClick={() => setActiveTab('transactions')}
                    className="text-xs text-brand-400 hover:underline font-semibold"
                  >
                    View All →
                  </button>
                </div>

                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs">
                    <thead>
                      <tr className="border-b border-slate-800 text-slate-400 uppercase text-[10px] tracking-wider">
                        <th className="pb-3 font-semibold">Description</th>
                        <th className="pb-3 font-semibold">Category</th>
                        <th className="pb-3 font-semibold">Date</th>
                        <th className="pb-3 font-semibold text-right">Amount</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-800/60">
                      {transactions.slice(0, 5).map((tx) => (
                        <tr key={tx.id} className="hover:bg-slate-800/40 transition-colors">
                          <td className="py-3 font-medium text-white max-w-[180px] truncate">
                            {tx.description}
                          </td>
                          <td className="py-3 text-slate-300">
                            <span className="px-2 py-0.5 rounded-md bg-slate-800 text-slate-300 text-[11px]">
                              {tx.categoryName || tx.type}
                            </span>
                          </td>
                          <td className="py-3 text-slate-400">
                            {new Date(tx.transactionDate).toLocaleDateString()}
                          </td>
                          <td className={`py-3 text-right font-bold ${
                            tx.type === 'INCOME' ? 'text-emerald-400' :
                            tx.type === 'EXPENSE' ? 'text-red-400' : 'text-blue-400'
                          }`}>
                            {tx.type === 'INCOME' ? '+' : tx.type === 'EXPENSE' ? '-' : ''}{fmt(tx.amount)}
                          </td>
                        </tr>
                      ))}
                      {transactions.length === 0 && (
                        <tr>
                          <td colSpan={4} className="py-6 text-center text-slate-500 text-xs">
                            No transactions found. Click "Record Transaction" above to start!
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: ACCOUNTS MANAGEMENT */}
        {activeTab === 'accounts' && (
          <div className="space-y-6">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-xl font-bold text-white">Your Financial Accounts</h2>
                <p className="text-xs text-slate-400">Manage checking, savings, credit cards, and cash wallets.</p>
              </div>
              <button
                onClick={() => setShowAccountModal(true)}
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow-md shadow-brand-500/20"
              >
                <Plus className="w-4 h-4" /> Add Account
              </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {accounts.map((acc) => (
                <div key={acc.id} className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between hover:border-slate-700 transition-colors">
                  <div>
                    <div className="flex items-center justify-between mb-3">
                      <span className="px-2.5 py-1 rounded-lg bg-slate-800 text-[10px] font-bold text-slate-300 uppercase tracking-wider">
                        {acc.accountType}
                      </span>
                      <button
                        onClick={() => handleDeleteAccount(acc.id)}
                        title="Delete Account"
                        className="p-1.5 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                    <h3 className="text-base font-bold text-white">{acc.name}</h3>
                    <p className="text-xs text-slate-400 mt-0.5">{acc.institutionName || 'Self-Managed'}</p>
                  </div>
                  <div className="mt-6 pt-4 border-t border-slate-800/80">
                    <div className="text-[10px] font-semibold text-slate-500 uppercase">Current Balance</div>
                    <div className="text-2xl font-black text-white mt-1">{fmt(acc.currentBalance)}</div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 3: TRANSACTIONS LEDGER */}
        {activeTab === 'transactions' && (
          <div className="space-y-6">
            <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
              <div>
                <h2 className="text-xl font-bold text-white">Transaction Ledger</h2>
                <p className="text-xs text-slate-400">Search and filter your double-entry transaction history.</p>
              </div>
              <button
                onClick={() => setShowTxModal(true)}
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow-md shadow-brand-500/20"
              >
                <Plus className="w-4 h-4" /> Record Transaction
              </button>
            </div>

            {/* Filter toolbar */}
            <div className="flex flex-col sm:flex-row items-center gap-3 bg-slate-900 p-3 rounded-2xl border border-slate-800">
              <div className="relative flex-1 w-full">
                <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  value={txSearch}
                  onChange={(e) => setTxSearch(e.target.value)}
                  placeholder="Search description or category..."
                  className="w-full pl-10 pr-4 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                />
              </div>

              <div className="flex items-center gap-1.5 w-full sm:w-auto">
                {['ALL', 'INCOME', 'EXPENSE', 'TRANSFER'].map((f) => (
                  <button
                    key={f}
                    onClick={() => setTxFilter(f)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-semibold capitalize transition-all ${
                      txFilter === f
                        ? 'bg-brand-600 text-white shadow'
                        : 'bg-slate-950 text-slate-400 hover:text-white border border-slate-800'
                    }`}
                  >
                    {f}
                  </button>
                ))}
              </div>
            </div>

            {/* Transactions table */}
            <div className="bg-slate-900 rounded-2xl border border-slate-800 overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead>
                    <tr className="border-b border-slate-800 text-slate-400 uppercase text-[10px] tracking-wider bg-slate-950/40">
                      <th className="p-4 font-semibold">Date</th>
                      <th className="p-4 font-semibold">Description</th>
                      <th className="p-4 font-semibold">Category</th>
                      <th className="p-4 font-semibold">Account</th>
                      <th className="p-4 font-semibold">Type</th>
                      <th className="p-4 font-semibold text-right">Amount</th>
                      <th className="p-4 font-semibold text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800/60">
                    {filteredTransactions.map((tx) => (
                      <tr key={tx.id} className="hover:bg-slate-800/40 transition-colors">
                        <td className="p-4 text-slate-400 whitespace-nowrap">
                          {new Date(tx.transactionDate).toLocaleDateString()}
                        </td>
                        <td className="p-4 font-medium text-white">{tx.description}</td>
                        <td className="p-4 text-slate-300">
                          <span className="px-2 py-0.5 rounded-md bg-slate-800 text-slate-300 text-[11px]">
                            {tx.categoryName || 'General'}
                          </span>
                        </td>
                        <td className="p-4 text-slate-300">{tx.accountName || 'Primary Account'}</td>
                        <td className="p-4">
                          <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                            tx.type === 'INCOME' ? 'bg-emerald-500/10 text-emerald-400' :
                            tx.type === 'EXPENSE' ? 'bg-red-500/10 text-red-400' :
                            'bg-blue-500/10 text-blue-400'
                          }`}>
                            {tx.type}
                          </span>
                        </td>
                        <td className={`p-4 text-right font-bold whitespace-nowrap ${
                          tx.type === 'INCOME' ? 'text-emerald-400' :
                          tx.type === 'EXPENSE' ? 'text-red-400' : 'text-blue-400'
                        }`}>
                          {tx.type === 'INCOME' ? '+' : tx.type === 'EXPENSE' ? '-' : ''}{fmt(tx.amount)}
                        </td>
                        <td className="p-4 text-right whitespace-nowrap">
                          <div className="inline-flex items-center gap-1.5">
                            <button
                              onClick={() => handleEditTransaction(tx)}
                              title="Edit"
                              className="p-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300"
                            >
                              <Pencil className="w-3.5 h-3.5" />
                            </button>
                            <button
                              onClick={() => handleDeleteTransaction(tx.id)}
                              title="Delete"
                              className="p-1.5 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                    {filteredTransactions.length === 0 && (
                      <tr>
                        <td colSpan={7} className="p-8 text-center text-slate-500 text-xs">
                          No transactions found matching the filter criteria.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 4: BUDGETS & GOALS */}
        {activeTab === 'budgets' && (
          <div className="space-y-8">
            {/* Budgets Section */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <h2 className="text-xl font-bold text-white">
                    Category Budgets ({getMonthLabel(getCurrentYearMonth().year, getCurrentYearMonth().month)})
                  </h2>
                  <p className="text-xs text-slate-400">Monthly limits with 80% warning and 100% exceeded thresholds.</p>
                </div>
                <button
                  onClick={() => setShowBudgetModal(true)}
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow"
                >
                  <Plus className="w-4 h-4" /> Set Budget
                </button>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                {budgets.map((b) => (
                  <div key={b.id} className="p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-3">
                    <div className="flex items-center justify-between">
                      <span className="font-bold text-sm text-white">{b.categoryName}</span>
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        b.exceeded ? 'bg-red-500/10 text-red-400 border border-red-500/20' :
                        b.thresholdReached ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20' :
                        'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20'
                      }`}>
                        {Number(b.percentageUsed || 0).toFixed(0)}%
                      </span>
                    </div>

                    <div className="w-full bg-slate-800 h-2 rounded-full overflow-hidden">
                      <div
                        className={`h-full rounded-full transition-all ${
                          b.exceeded ? 'bg-red-500' :
                          b.thresholdReached ? 'bg-amber-400' : 'bg-brand-400'
                        }`}
                        style={{ width: `${Math.min(Number(b.percentageUsed || 0), 100)}%` }}
                      ></div>
                    </div>

                    <div className="flex justify-between items-center text-xs text-slate-400">
                      <span>Spent: <strong className="text-white">{fmt(b.spentAmount)}</strong></span>
                      <div className="flex items-center gap-2">
                        <span>Limit: <strong className="text-white">{fmt(b.budgetAmount)}</strong></span>
                        <button
                          onClick={() => handleDeleteBudget(b.id)}
                          title="Delete Budget"
                          className="p-1 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                        >
                          <Trash2 className="w-3 h-3" />
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
                {budgets.length === 0 && (
                  <div className="col-span-full p-8 text-center text-slate-500 text-xs bg-slate-900 rounded-2xl border border-slate-800">
                    No budgets active this month. Click "Set Budget" to track category spending!
                  </div>
                )}
              </div>
            </div>

            {/* Savings Goals Section */}
            <div className="space-y-4 pt-4 border-t border-slate-800">
              <div className="flex items-center justify-between">
                <div>
                  <h2 className="text-xl font-bold text-white">Savings Goals</h2>
                  <p className="text-xs text-slate-400">Track target milestones and direct account funding.</p>
                </div>
                <button
                  onClick={() => setShowGoalModal(true)}
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs shadow"
                >
                  <Plus className="w-4 h-4" /> New Goal
                </button>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                {goals.map((g) => (
                  <div key={g.id} className="p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-3">
                    <div className="flex items-center justify-between">
                      <h3 className="font-bold text-sm text-white">{g.name}</h3>
                      <span className="text-xs font-bold text-purple-400">
                        {Number(g.percentageCompleted || 0).toFixed(0)}%
                      </span>
                    </div>

                    <div className="w-full bg-slate-800 h-2 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-purple-500 rounded-full transition-all"
                        style={{ width: `${Math.min(Number(g.percentageCompleted || 0), 100)}%` }}
                      ></div>
                    </div>

                    <div className="flex justify-between text-xs text-slate-400">
                      <span>Saved: <strong className="text-white">{fmt(g.currentAmount)}</strong></span>
                      <span>Target: <strong className="text-white">{fmt(g.targetAmount)}</strong></span>
                    </div>

                    <div className="pt-2 text-[11px] text-slate-500 flex items-center justify-between gap-2">
                      <span>Due: {new Date(g.targetDate).toLocaleDateString()} · {g.daysRemaining}d left</span>
                      <div className="flex items-center gap-1.5">
                        <button
                          onClick={() => setContributingGoal(g)}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-purple-600 hover:bg-purple-500 text-white font-semibold text-[10px]"
                        >
                          <PiggyBank className="w-3 h-3" /> Add Money
                        </button>
                        <button
                          onClick={() => handleDeleteGoal(g.id)}
                          title="Delete Goal"
                          className="p-1 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400"
                        >
                          <Trash2 className="w-3 h-3" />
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
                {goals.length === 0 && (
                  <div className="col-span-full p-8 text-center text-slate-500 text-xs bg-slate-900 rounded-2xl border border-slate-800">
                    No savings goals created yet. Click "New Goal" to set a milestone!
                  </div>
                )}
              </div>
            </div>
          </div>
        )}

        {/* TAB: RECURRING TRANSACTIONS */}
        {activeTab === 'recurring' && (
          <RecurringView
            recurring={recurring}
            accounts={accounts}
            categories={categories}
            fmt={fmt}
            onRefresh={loadData}
          />
        )}

        {/* TAB: CUSTOM CATEGORIES */}
        {activeTab === 'categories' && (
          <CategoriesView categories={categories} onRefresh={loadData} />
        )}

        {/* TAB 5: REPORTS & EXPORTS */}
        {activeTab === 'reports' && (
          <ReportsView
            accounts={accounts}
            onDownloadReport={downloadReport}
            onOpenCsvImport={() => setShowCsvImportModal(true)}
          />
        )}
      </main>

      {/* RECORD TRANSACTION MODAL */}
      {showTxModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-lg font-bold text-white mb-4">Record Transaction</h3>
            <form onSubmit={handleCreateTransaction} className="space-y-4">
              {/* Type Switcher */}
              <div className="flex bg-slate-950 p-1 rounded-xl border border-slate-800 text-xs font-semibold">
                {(['EXPENSE', 'INCOME', 'TRANSFER'] as const).map((t) => (
                  <button
                    key={t}
                    type="button"
                    onClick={() => setTxType(t)}
                    className={`flex-1 py-1.5 rounded-lg capitalize transition-all ${
                      txType === t ? 'bg-brand-600 text-white shadow' : 'text-slate-400 hover:text-white'
                    }`}
                  >
                    {t}
                  </button>
                ))}
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">
                  {txType === 'TRANSFER' ? 'Source Account' : 'Account'}
                </label>
                <select
                  value={txAccountId}
                  onChange={(e) => setTxAccountId(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none"
                  required
                >
                  <option value="" disabled>Select account</option>
                  {accounts.map((a) => (
                    <option key={a.id} value={a.id}>{a.name} ({fmt(a.currentBalance)})</option>
                  ))}
                </select>
              </div>

              {txType === 'TRANSFER' && (
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Destination Account</label>
                  <select
                    value={txDestAccountId}
                    onChange={(e) => setTxDestAccountId(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none"
                    required
                  >
                    <option value="" disabled>Select target account</option>
                    {accounts.filter((a) => a.id !== txAccountId).map((a) => (
                      <option key={a.id} value={a.id}>{a.name} ({fmt(a.currentBalance)})</option>
                    ))}
                  </select>
                </div>
              )}

              {txType !== 'TRANSFER' && (
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Category</label>
                  <select
                    value={txCategoryId}
                    onChange={(e) => setTxCategoryId(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none"
                    required
                  >
                    <option value="" disabled>Select category</option>
                    {categories.filter((c) => c.type === txType).map((c) => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>
              )}

              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Amount ({currency})</label>
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  value={txAmount}
                  onChange={(e) => setTxAmount(e.target.value)}
                  placeholder="0.00"
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>

              <div>
                <label className="flex items-center justify-between text-xs font-semibold text-slate-300 mb-1">
                  <span>Description</span>
                  {autoSuggestedCat && (
                    <span className="inline-flex items-center gap-1 text-[10px] text-emerald-400 font-medium">
                      <Sparkles className="w-3 h-3" /> Category auto-suggested
                    </span>
                  )}
                </label>
                <input
                  type="text"
                  value={txDescription}
                  onChange={(e) => {
                    const val = e.target.value;
                    setTxDescription(val);
                    const suggested = suggestCategoryId(val, txType, categories);
                    if (suggested && !editingTxId) {
                      setTxCategoryId(suggested);
                      setAutoSuggestedCat(true);
                    }
                  }}
                  placeholder="e.g. Swiggy dinner, Netflix, Salary"
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>

              <div className="flex justify-end gap-2 pt-3">
                <button
                  type="button"
                  onClick={() => setShowTxModal(false)}
                  className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-semibold shadow"
                >
                  Record
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* CREATE ACCOUNT MODAL */}
      {showAccountModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-lg font-bold text-white mb-4">Create Financial Account</h3>
            <form onSubmit={handleCreateAccount} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Account Name</label>
                <input
                  type="text"
                  value={newAccName}
                  onChange={(e) => setNewAccName(e.target.value)}
                  placeholder="e.g. Primary Checking"
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Account Type</label>
                <select
                  value={newAccType}
                  onChange={(e) => setNewAccType(e.target.value as any)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none"
                >
                  <option value="BANK">Bank Account</option>
                  <option value="SAVINGS">Savings</option>
                  <option value="CREDIT_CARD">Credit Card</option>
                  <option value="DIGITAL_WALLET">Digital Wallet</option>
                  <option value="INVESTMENT">Investment</option>
                  <option value="CASH">Cash Wallet</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Initial Balance</label>
                <input
                  type="number"
                  step="0.01"
                  value={newAccBalance}
                  onChange={(e) => setNewAccBalance(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Institution (Optional)</label>
                <input
                  type="text"
                  value={newAccInstitution}
                  onChange={(e) => setNewAccInstitution(e.target.value)}
                  placeholder="e.g. Chase, Bank of America"
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                />
              </div>
              <div className="flex justify-end gap-2 pt-3">
                <button
                  type="button"
                  onClick={() => setShowAccountModal(false)}
                  className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-semibold shadow"
                >
                  Create
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* CREATE BUDGET MODAL */}
      {showBudgetModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-lg font-bold text-white mb-4">Set Category Budget</h3>
            <form onSubmit={handleCreateBudget} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Category</label>
                <select
                  value={budgetCategoryId}
                  onChange={(e) => setBudgetCategoryId(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none"
                  required
                >
                  <option value="" disabled>Select expense category</option>
                  {categories.filter((c) => c.type === 'EXPENSE').map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Monthly Limit ($)</label>
                <input
                  type="number"
                  step="0.01"
                  min="1"
                  value={budgetLimit}
                  onChange={(e) => setBudgetLimit(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>
              <div className="flex justify-end gap-2 pt-3">
                <button
                  type="button"
                  onClick={() => setShowBudgetModal(false)}
                  className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-semibold shadow"
                >
                  Set Budget
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* CREATE GOAL MODAL */}
      {showGoalModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-lg font-bold text-white mb-4">Create Savings Goal</h3>
            <form onSubmit={handleCreateGoal} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Goal Name</label>
                <input
                  type="text"
                  value={goalName}
                  onChange={(e) => setGoalName(e.target.value)}
                  placeholder="e.g. Vacation Fund, Car Down Payment"
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Target Amount ($)</label>
                <input
                  type="number"
                  step="0.01"
                  min="1"
                  value={goalTarget}
                  onChange={(e) => setGoalTarget(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">Target Completion Date</label>
                <input
                  type="date"
                  value={goalDate}
                  onChange={(e) => setGoalDate(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-xl text-xs text-white focus:outline-none focus:border-brand-500"
                  required
                />
              </div>
              <div className="flex justify-end gap-2 pt-3">
                <button
                  type="button"
                  onClick={() => setShowGoalModal(false)}
                  className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-purple-600 hover:bg-purple-500 text-white rounded-xl text-xs font-semibold shadow"
                >
                  Create Goal
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* NOTIFICATIONS MODAL */}
      {showNotifications && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-start justify-end p-4 sm:p-6">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 max-w-sm w-full shadow-2xl space-y-4">
            <div className="flex items-center justify-between border-b border-slate-800 pb-3">
              <div className="flex items-center gap-2">
                <Bell className="w-4 h-4 text-brand-400" />
                <h3 className="font-bold text-sm text-white">Notifications</h3>
              </div>
              <button
                onClick={() => setShowNotifications(false)}
                className="text-xs text-slate-400 hover:text-white"
              >
                ✕
              </button>
            </div>

            <div className="space-y-2.5 max-h-80 overflow-y-auto pr-1">
              {notifications.map((n) => (
                <div key={n.id} className="p-3 bg-slate-950/70 border border-slate-800/80 rounded-xl text-xs space-y-1">
                  <div className="font-semibold text-white flex items-center justify-between">
                    <span>{n.title}</span>
                    <span className="text-[10px] text-slate-500">
                      {new Date(n.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                  <p className="text-slate-400 leading-relaxed text-[11px]">{n.message}</p>
                </div>
              ))}
              {notifications.length === 0 && (
                <p className="text-center py-6 text-xs text-slate-500">No new notifications.</p>
              )}
            </div>

            {notifications.length > 0 && (
              <button
                onClick={async () => {
                  await api.post('/notifications/mark-all-read');
                  setUnreadCount(0);
                  loadData();
                }}
                className="w-full py-1.5 bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-300 rounded-lg transition-colors"
              >
                Mark all as read
              </button>
            )}
          </div>
        </div>
      )}
      {/* GOAL CONTRIBUTION MODAL */}
      {contributingGoal && (
        <GoalContributeModal
          goal={contributingGoal}
          accounts={accounts}
          fmt={fmt}
          onClose={() => setContributingGoal(null)}
          onContributed={loadData}
        />
      )}
      {/* CSV IMPORT MODAL */}
      {showCsvImportModal && (
        <CsvImportModal
          accounts={accounts}
          onClose={() => setShowCsvImportModal(false)}
          onImported={loadData}
        />
      )}
    </div>
  );
}
