import React, { useState, useEffect } from 'react';
import {
  Wallet,
  Plus,
  TrendingUp,
  CreditCard,
  Bell,
  FileText,
  Download,
  LogOut,
  Search
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell
} from 'recharts';
import { api } from './api/client';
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
  NotificationItem
} from './types';

export default function App() {
  // Auth state
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('fintrack_token'));
  const [user, setUser] = useState<User | null>(() => {
    const saved = localStorage.getItem('fintrack_user');
    return saved ? JSON.parse(saved) : null;
  });

  // Navigation tab
  const [activeTab, setActiveTab] = useState<'dashboard' | 'accounts' | 'transactions' | 'budgets' | 'reports'>('dashboard');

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
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  // Modals
  const [showTxModal, setShowTxModal] = useState(false);
  const [showAccountModal, setShowAccountModal] = useState(false);
  const [showBudgetModal, setShowBudgetModal] = useState(false);
  const [showGoalModal, setShowGoalModal] = useState(false);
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
  const [newAccType, setNewAccType] = useState<Account['accountType']>('CHECKING');
  const [newAccBalance, setNewAccBalance] = useState('1000.00');
  const [newAccInstitution, setNewAccInstitution] = useState('');

  // Budget form state
  const [budgetCategoryId, setBudgetCategoryId] = useState('');
  const [budgetLimit, setBudgetLimit] = useState('500.00');

  // Goal form state
  const [goalName, setGoalName] = useState('');
  const [goalTarget, setGoalTarget] = useState('5000.00');
  const [goalDate, setGoalDate] = useState('2026-12-31');

  // Fetch all user data
  const loadData = async () => {
    if (!token) return;
    try {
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
        notifCountRes,
        notifRes
      ] = await Promise.allSettled([
        api.get('/analytics/dashboard'),
        api.get('/analytics/cash-flow?months=6'),
        api.get('/analytics/category-spending'),
        api.get('/analytics/health-score'),
        api.get('/accounts'),
        api.get('/categories'),
        api.get('/transactions?page=0&size=50'),
        api.get('/budgets/status?year=2026&month=9'),
        api.get('/goals'),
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
      if (notifCountRes.status === 'fulfilled') setUnreadCount(notifCountRes.value.data.data?.unreadCount || 0);
      if (notifRes.status === 'fulfilled') setNotifications(notifRes.value.data.data?.content || []);
    } catch (e) {
      console.error('Error fetching data:', e);
    }
  };

  useEffect(() => {
    if (token) {
      loadData();
    }
  }, [token]);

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
      const { accessToken, user: loggedUser } = res.data.data;
      localStorage.setItem('fintrack_token', accessToken);
      localStorage.setItem('fintrack_user', JSON.stringify(loggedUser));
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
      const { accessToken, user: newUser } = res.data.data;
      localStorage.setItem('fintrack_token', accessToken);
      localStorage.setItem('fintrack_user', JSON.stringify(newUser));
      setToken(accessToken);
      setUser(newUser);
    } catch (err: any) {
      setAuthError(err.response?.data?.message || 'Registration failed. Try a different email.');
    } finally {
      setAuthLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('fintrack_token');
    localStorage.removeItem('fintrack_user');
    setToken(null);
    setUser(null);
  };

  // Transaction submission
  const handleCreateTransaction = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!txAccountId || !txAmount) return;
    try {
      await api.post('/transactions', {
        accountId: txAccountId,
        categoryId: txType !== 'TRANSFER' ? txCategoryId || undefined : undefined,
        destinationAccountId: txType === 'TRANSFER' ? txDestAccountId || undefined : undefined,
        type: txType,
        amount: parseFloat(txAmount),
        transactionDate: new Date().toISOString(),
        description: txDescription || `${txType} transaction`
      });
      setShowTxModal(false);
      setTxAmount('');
      setTxDescription('');
      await loadData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error recording transaction');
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
      await api.post('/budgets', {
        categoryId: budgetCategoryId,
        monthlyLimit: parseFloat(budgetLimit),
        year: 2026,
        month: 9,
        alertThreshold: 80.0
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
  const fmt = (n?: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: user?.currency || 'USD'
    }).format(n || 0);
  };

  // Filtered transactions list
  const filteredTransactions = transactions.filter((t) => {
    const matchesType = txFilter === 'ALL' || t.type === txFilter;
    const matchesSearch =
      !txSearch ||
      t.description.toLowerCase().includes(txSearch.toLowerCase()) ||
      (t.categoryName && t.categoryName.toLowerCase().includes(txSearch.toLowerCase()));
    return matchesType && matchesSearch;
  });

  // If not authenticated, show modern login/register screen
  if (!token) {
    return (
      <div className="min-h-screen bg-slate-950 text-white flex flex-col justify-center items-center p-4">
        <div className="w-full max-w-md bg-slate-900/90 border border-slate-800 rounded-3xl p-8 shadow-2xl backdrop-blur-xl">
          <div className="flex items-center justify-center gap-3 mb-6">
            <div className="p-3 bg-brand-500/20 text-brand-400 rounded-2xl border border-brand-500/30">
              <Wallet className="w-8 h-8" />
            </div>
            <div>
              <h1 className="text-2xl font-black tracking-tight">
                Fin<span className="text-brand-400">Track</span>
              </h1>
              <p className="text-xs text-slate-400">Enterprise Personal Finance</p>
            </div>
          </div>

          <div className="flex bg-slate-950 p-1 rounded-xl mb-6 border border-slate-800 text-sm font-medium">
            <button
              onClick={() => { setAuthMode('login'); setAuthError(''); }}
              className={`flex-1 py-2 rounded-lg transition-all ${
                authMode === 'login' ? 'bg-brand-600 text-white shadow' : 'text-slate-400 hover:text-white'
              }`}
            >
              Sign In
            </button>
            <button
              onClick={() => { setAuthMode('register'); setAuthError(''); }}
              className={`flex-1 py-2 rounded-lg transition-all ${
                authMode === 'register' ? 'bg-brand-600 text-white shadow' : 'text-slate-400 hover:text-white'
              }`}
            >
              Create Account
            </button>
          </div>

          {authError && (
            <div className="p-3 rounded-xl bg-red-500/10 border border-red-500/20 text-red-400 text-xs mb-4">
              {authError}
            </div>
          )}

          {authMode === 'login' ? (
            <form onSubmit={handleLogin} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Email Address</label>
                <input
                  type="email"
                  value={loginEmail}
                  onChange={(e) => setLoginEmail(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                  placeholder="name@example.com"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Password</label>
                <input
                  type="password"
                  value={loginPassword}
                  onChange={(e) => setLoginPassword(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                  placeholder="••••••••"
                  required
                />
              </div>
              <button
                type="submit"
                disabled={authLoading}
                className="w-full py-3 bg-brand-600 hover:bg-brand-500 font-semibold rounded-xl text-sm transition-all shadow-lg shadow-brand-500/20 disabled:opacity-50"
              >
                {authLoading ? 'Signing In...' : 'Sign In to Dashboard'}
              </button>
              <div className="pt-2 text-center">
                <button
                  type="button"
                  onClick={() => {
                    setLoginEmail('roshan@example.com');
                    setLoginPassword('Password123!');
                  }}
                  className="text-xs text-brand-400 hover:underline"
                >
                  ⚡ Auto-fill Test Credentials
                </button>
              </div>
            </form>
          ) : (
            <form onSubmit={handleRegister} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Full Name</label>
                <input
                  type="text"
                  value={regFullName}
                  onChange={(e) => setRegFullName(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                  placeholder="Alex Morgan"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Email Address</label>
                <input
                  type="email"
                  value={regEmail}
                  onChange={(e) => setRegEmail(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                  placeholder="alex@example.com"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Password</label>
                <input
                  type="password"
                  value={regPassword}
                  onChange={(e) => setRegPassword(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                  placeholder="At least 8 characters"
                  required
                />
              </div>
              <button
                type="submit"
                disabled={authLoading}
                className="w-full py-3 bg-brand-600 hover:bg-brand-500 font-semibold rounded-xl text-sm transition-all shadow-lg shadow-brand-500/20 disabled:opacity-50"
              >
                {authLoading ? 'Creating Account...' : 'Create Free Account'}
              </button>
            </form>
          )}
        </div>
      </div>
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
          <nav className="hidden md:flex items-center gap-1 bg-slate-950/60 p-1 rounded-xl border border-slate-800">
            {(['dashboard', 'accounts', 'transactions', 'budgets', 'reports'] as const).map((tab) => (
              <button
                key={tab}
                onClick={() => setActiveTab(tab)}
                className={`px-4 py-1.5 rounded-lg text-xs font-semibold capitalize transition-all ${
                  activeTab === tab
                    ? 'bg-slate-800 text-brand-400 shadow-sm'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                {tab === 'budgets' ? 'Budgets & Goals' : tab}
              </button>
            ))}
          </nav>

          {/* User & Notifications Action */}
          <div className="flex items-center gap-3">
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
                <div className="text-[10px] text-slate-400">{user?.currency || 'USD'}</div>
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
                      {healthScore?.totalScore || 85}
                      <span className="text-slate-500 text-2xl font-bold">/100</span>
                    </div>
                    <p className="text-xs text-slate-400 mt-1">Multi-factor algorithmic score</p>
                  </div>

                  {/* 4 Pillars */}
                  <div className="space-y-3 text-xs">
                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Savings Rate Score</span>
                        <span>{healthScore?.savingsRateScore || 25}/30</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-brand-400 h-full rounded-full" style={{ width: `${((healthScore?.savingsRateScore || 25)/30)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Debt-to-Income Score</span>
                        <span>{healthScore?.debtToIncomeScore || 22}/25</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-blue-400 h-full rounded-full" style={{ width: `${((healthScore?.debtToIncomeScore || 22)/25)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Budget Adherence</span>
                        <span>{healthScore?.budgetAdherenceScore || 20}/25</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-emerald-400 h-full rounded-full" style={{ width: `${((healthScore?.budgetAdherenceScore || 20)/25)*100}%` }}></div>
                      </div>
                    </div>

                    <div>
                      <div className="flex justify-between text-slate-300 font-medium mb-1">
                        <span>Emergency Fund</span>
                        <span>{healthScore?.emergencyFundScore || 18}/20</span>
                      </div>
                      <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
                        <div className="bg-purple-400 h-full rounded-full" style={{ width: `${((healthScore?.emergencyFundScore || 18)/20)*100}%` }}></div>
                      </div>
                    </div>
                  </div>
                </div>

                <div className="mt-4 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80 text-xs text-slate-400">
                  <div className="font-semibold text-slate-200 mb-1">💡 Key Recommendation:</div>
                  {healthScore?.recommendations?.[0] || 'Maintain healthy emergency savings and keep discretionary spending under 80% of budget limits.'}
                </div>
              </div>

              {/* 6-Month Cash Flow Bar Chart (2 cols) */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 lg:col-span-2">
                <div className="flex items-center justify-between mb-4">
                  <div>
                    <h3 className="font-bold text-sm text-white">Cash Flow Breakdown</h3>
                    <p className="text-xs text-slate-400">Monthly Income vs. Expenses</p>
                  </div>
                </div>
                <div className="h-64 w-full">
                  {cashFlow.length > 0 ? (
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={cashFlow}>
                        <XAxis dataKey="month" stroke="#64748b" fontSize={11} />
                        <YAxis stroke="#64748b" fontSize={11} tickFormatter={(v) => `$${v}`} />
                        <Tooltip
                          contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '8px' }}
                          itemStyle={{ fontSize: '12px' }}
                          formatter={(value: any) => fmt(value)}
                        />
                        <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
                        <Bar dataKey="income" name="Income" fill="#22c55e" radius={[4, 4, 0, 0]} />
                        <Bar dataKey="expense" name="Expenses" fill="#ef4444" radius={[4, 4, 0, 0]} />
                      </BarChart>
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
                          dataKey="totalAmount"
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
                      <span className="font-semibold">{cs.percentage?.toFixed(1)}%</span>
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
                      <span className="w-2.5 h-2.5 rounded-full bg-emerald-400"></span>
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
                      </tr>
                    ))}
                    {filteredTransactions.length === 0 && (
                      <tr>
                        <td colSpan={6} className="p-8 text-center text-slate-500 text-xs">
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
                  <h2 className="text-xl font-bold text-white">Category Budgets (September 2026)</h2>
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
                        b.status === 'EXCEEDED' ? 'bg-red-500/10 text-red-400 border border-red-500/20' :
                        b.status === 'WARNING' ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20' :
                        'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20'
                      }`}>
                        {b.percentageUsed.toFixed(0)}%
                      </span>
                    </div>

                    <div className="w-full bg-slate-800 h-2 rounded-full overflow-hidden">
                      <div
                        className={`h-full rounded-full transition-all ${
                          b.status === 'EXCEEDED' ? 'bg-red-500' :
                          b.status === 'WARNING' ? 'bg-amber-400' : 'bg-brand-400'
                        }`}
                        style={{ width: `${Math.min(b.percentageUsed, 100)}%` }}
                      ></div>
                    </div>

                    <div className="flex justify-between text-xs text-slate-400">
                      <span>Spent: <strong className="text-white">{fmt(b.spentAmount)}</strong></span>
                      <span>Limit: <strong className="text-white">{fmt(b.monthlyLimit)}</strong></span>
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
                        {g.progressPercentage?.toFixed(0) || 0}%
                      </span>
                    </div>

                    <div className="w-full bg-slate-800 h-2 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-purple-500 rounded-full transition-all"
                        style={{ width: `${Math.min(g.progressPercentage || 0, 100)}%` }}
                      ></div>
                    </div>

                    <div className="flex justify-between text-xs text-slate-400">
                      <span>Saved: <strong className="text-white">{fmt(g.currentAmount)}</strong></span>
                      <span>Target: <strong className="text-white">{fmt(g.targetAmount)}</strong></span>
                    </div>

                    <div className="pt-2 text-[11px] text-slate-500 flex items-center justify-between">
                      <span>Due: {new Date(g.targetDate).toLocaleDateString()}</span>
                      <span className="font-medium text-slate-400">{g.remainingDays} days left</span>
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

        {/* TAB 5: REPORTS & EXPORTS */}
        {activeTab === 'reports' && (
          <div className="space-y-6">
            <div>
              <h2 className="text-xl font-bold text-white">Financial Reports & Exports</h2>
              <p className="text-xs text-slate-400">Generate and download official CSV data and OpenPDF statements.</p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {/* CSV Export Card */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
                <div>
                  <div className="p-3 bg-emerald-500/10 text-emerald-400 rounded-xl w-fit mb-3">
                    <FileText className="w-6 h-6" />
                  </div>
                  <h3 className="font-bold text-base text-white">Transactions CSV Export</h3>
                  <p className="text-xs text-slate-400 mt-1 leading-relaxed">
                    Stream your full transactional ledger formatted with ISO timestamps, debit/credit categorizations, and accounts.
                  </p>
                </div>
                <button
                  onClick={() => downloadReport('/reports/export/transactions/csv', 'transactions_export.csv')}
                  className="w-full py-2.5 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
                >
                  <Download className="w-4 h-4" /> Download CSV
                </button>
              </div>

              {/* PDF Account Statement */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
                <div>
                  <div className="p-3 bg-blue-500/10 text-blue-400 rounded-xl w-fit mb-3">
                    <FileText className="w-6 h-6" />
                  </div>
                  <h3 className="font-bold text-base text-white">Bank Account Statement</h3>
                  <p className="text-xs text-slate-400 mt-1 leading-relaxed">
                    Official OpenPDF document with account summary KPI cards, deposit/withdrawal totals, and ledger table.
                  </p>
                </div>
                <button
                  onClick={() => {
                    if (accounts.length > 0) {
                      downloadReport(`/reports/export/statement/pdf?accountId=${accounts[0].id}`, 'account_statement.pdf');
                    } else {
                      alert('Please create an account first.');
                    }
                  }}
                  className="w-full py-2.5 px-4 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
                >
                  <Download className="w-4 h-4" /> Download PDF Statement
                </button>
              </div>

              {/* PDF Monthly Summary */}
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col justify-between space-y-4">
                <div>
                  <div className="p-3 bg-purple-500/10 text-purple-400 rounded-xl w-fit mb-3">
                    <FileText className="w-6 h-6" />
                  </div>
                  <h3 className="font-bold text-base text-white">Monthly Summary PDF</h3>
                  <p className="text-xs text-slate-400 mt-1 leading-relaxed">
                    Executive monthly performance report summarizing cash flows, category budget adherence, and net savings.
                  </p>
                </div>
                <button
                  onClick={() => downloadReport('/reports/export/monthly-summary/pdf?year=2026&month=9', 'monthly_summary_september_2026.pdf')}
                  className="w-full py-2.5 px-4 rounded-xl bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs flex items-center justify-center gap-2 transition-all shadow"
                >
                  <Download className="w-4 h-4" /> Download Summary PDF
                </button>
              </div>
            </div>
          </div>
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
                <label className="block text-xs font-semibold text-slate-300 mb-1">Amount ({user?.currency || 'USD'})</label>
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
                <label className="block text-xs font-semibold text-slate-300 mb-1">Description</label>
                <input
                  type="text"
                  value={txDescription}
                  onChange={(e) => setTxDescription(e.target.value)}
                  placeholder="e.g. Grocery shopping, Paycheck"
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
                  <option value="CHECKING">Checking</option>
                  <option value="SAVINGS">Savings</option>
                  <option value="CREDIT_CARD">Credit Card</option>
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
                  await api.patch('/notifications/read-all');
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
    </div>
  );
}
