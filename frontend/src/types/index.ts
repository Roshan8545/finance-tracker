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
  accountType: 'CHECKING' | 'SAVINGS' | 'CREDIT_CARD' | 'INVESTMENT' | 'CASH';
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
  destinationAccountId?: string;
  destinationAccountName?: string;
}

export interface DashboardSummary {
  netWorth: number;
  totalAssets: number;
  totalLiabilities: number;
  monthlyIncome: number;
  monthlyExpenses: number;
  savingsRate: number;
  recentTransactions: Transaction[];
  activeBudgetsCount: number;
  exceededBudgetsCount: number;
  savingsGoalsProgress: number;
}

export interface CashFlowData {
  month: string;
  income: number;
  expense: number;
  netSavings: number;
}

export interface CategorySpending {
  categoryId: string;
  categoryName: string;
  totalAmount: number;
  percentage: number;
  colorHex: string;
  icon: string;
}

export interface HealthScore {
  totalScore: number;
  rating: 'EXCELLENT' | 'GOOD' | 'FAIR' | 'POOR';
  savingsRateScore: number;
  debtToIncomeScore: number;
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
  monthlyLimit: number;
  spentAmount: number;
  remainingAmount: number;
  percentageUsed: number;
  status: 'NORMAL' | 'WARNING' | 'EXCEEDED';
}

export interface SavingsGoal {
  id: string;
  name: string;
  targetAmount: number;
  currentAmount: number;
  targetDate: string;
  status: 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  progressPercentage: number;
  remainingDays: number;
}

export interface NotificationItem {
  id: string;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt: string;
}
