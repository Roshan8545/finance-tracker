export interface User {
  id: string;
  email: string;
  fullName: string;
  currency: string;
  roles: string[];
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface Account {
  id: string;
  name: string;
  accountType: 'CASH' | 'BANK' | 'SAVINGS' | 'CREDIT_CARD' | 'DIGITAL_WALLET' | 'INVESTMENT';
  currentBalance: number;
  currency: string;
  institutionName?: string;
  accountNumberMasked?: string;
  status: 'ACTIVE' | 'ARCHIVED' | 'CLOSED';
}

export interface Category {
  id: string;
  name: string;
  type: 'INCOME' | 'EXPENSE';
  icon: string;
  colorHex: string;
  isSystemDefault: boolean;
}

export interface Transaction {
  id: string;
  accountId: string;
  accountName?: string;
  categoryId?: string;
  categoryName?: string;
  categoryIcon?: string;
  categoryColor?: string;
  type: 'INCOME' | 'EXPENSE' | 'TRANSFER';
  amount: number;
  currency: string;
  transactionDate: string;
  description: string;
  notes?: string;
  paymentMethod?: string;
  targetAccountId?: string;
  targetAccountName?: string;
}

export interface DashboardSummary {
  netWorth: number;
  totalAssets: number;
  totalLiabilities: number;
  currentMonthIncome: number;
  currentMonthExpenses: number;
  savingsRate: number;
  recentTransactions: Transaction[];
  activeBudgetCount: number;
  exceededBudgetCount: number;
  activeGoalsCount: number;
}

export interface CashFlowData {
  period: string;
  year: number;
  month: number;
  income: number;
  expense: number;
  netSavings: number;
  savingsRate: number;
}

export interface CategorySpending {
  categoryId: string;
  categoryName: string;
  amount: number;
  percentageOfTotal: number;
  colorHex: string;
  icon: string;
}

export interface HealthScore {
  overallScore: number;
  rating: 'EXCELLENT' | 'GOOD' | 'FAIR' | 'POOR';
  savingsRateScore: number;
  debtToAssetScore: number;
  budgetAdherenceScore: number;
  emergencyFundScore: number;
  recommendations: string[];
}

export interface BudgetStatus {
  id: string;
  categoryId: string;
  categoryName: string;
  categoryIcon: string;
  categoryColor: string;
  periodMonth: number;
  periodYear: number;
  budgetAmount: number;
  spentAmount: number;
  remainingAmount: number;
  percentageUsed: number;
  alertThresholdPercentage: number;
  exceeded: boolean;
  thresholdReached: boolean;
  active: boolean;
}

export interface SavingsGoal {
  id: string;
  name: string;
  targetAmount: number;
  currentAmount: number;
  remainingAmount: number;
  percentageCompleted: number;
  targetDate: string;
  status: 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  daysRemaining: number;
}

export interface NotificationItem {
  id: string;
  title: string;
  message: string;
  type: string;
  read?: boolean;
  isRead?: boolean;
  createdAt: string;
}

export interface RecurringTransaction {
  id: string;
  accountId: string;
  accountName?: string;
  categoryId?: string;
  categoryName?: string;
  amount: number;
  type: 'INCOME' | 'EXPENSE';
  description: string;
  frequency: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'YEARLY';
  startDate: string;
  nextRunDate: string;
  endDate?: string;
  active: boolean;
  lastProcessedAt?: string;
}
