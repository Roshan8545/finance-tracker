-- ==============================================================================
-- V2: Financial Planning & Automation Schema (Budgets, Savings Goals, Contributions, Recurring)
-- ==============================================================================

-- Budgets Table (Monthly category-wise limits)
CREATE TABLE budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id UUID NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    period_month INT NOT NULL,
    period_year INT NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    alert_threshold_percentage INT DEFAULT 80 NOT NULL,
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uq_budget_user_cat_period UNIQUE (user_id, category_id, period_month, period_year),
    CONSTRAINT chk_budget_month CHECK (period_month BETWEEN 1 AND 12),
    CONSTRAINT chk_budget_amount_pos CHECK (amount > 0),
    CONSTRAINT chk_threshold_range CHECK (alert_threshold_percentage BETWEEN 1 AND 100)
);

CREATE INDEX idx_budgets_user_period ON budgets(user_id, period_year, period_month);

-- Savings Goals Table
CREATE TABLE savings_goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    target_amount NUMERIC(19, 4) NOT NULL,
    current_amount NUMERIC(19, 4) DEFAULT 0.0000 NOT NULL,
    target_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'IN_PROGRESS' NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_goal_target_pos CHECK (target_amount > 0),
    CONSTRAINT chk_goal_current_nonneg CHECK (current_amount >= 0),
    CONSTRAINT chk_goal_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_goals_user_status ON savings_goals(user_id, status);

-- Goal Contributions Table
CREATE TABLE goal_contributions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    goal_id UUID NOT NULL REFERENCES savings_goals(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    transaction_id UUID REFERENCES transactions(id) ON DELETE SET NULL,
    amount NUMERIC(19, 4) NOT NULL,
    contribution_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    notes VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_contrib_amount_pos CHECK (amount > 0)
);

CREATE INDEX idx_contributions_goal ON goal_contributions(goal_id);
CREATE INDEX idx_contributions_user ON goal_contributions(user_id);

-- Recurring Transactions Table
CREATE TABLE recurring_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    account_id UUID NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    category_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    amount NUMERIC(19, 4) NOT NULL,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(255) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    next_run_date DATE NOT NULL,
    end_date DATE,
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    last_processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_rec_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_rec_freq CHECK (frequency IN ('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY')),
    CONSTRAINT chk_rec_amount_pos CHECK (amount > 0)
);

CREATE INDEX idx_recurring_next_run ON recurring_transactions(next_run_date, is_active);
CREATE INDEX idx_recurring_user ON recurring_transactions(user_id);
