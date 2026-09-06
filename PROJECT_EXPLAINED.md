# 📘 FinTrack — Complete Project Guide & Explanation

> **Who is this guide for?**  
> If you have **zero prior knowledge** about this project, this document is written specifically for you! It explains what FinTrack is, why it was built, how each part works in plain English, and provides a **simple script** you can use to explain or demonstrate this project to anyone (friends, interviewers, or teammates).

---

## 📑 Table of Contents
1. [The 30-Second Elevator Pitch](#1-the-30-second-elevator-pitch)
2. [What Problem Does FinTrack Solve?](#2-what-problem-does-fintrack-solve)
3. [How the System Works (High-Level Architecture)](#3-how-the-system-works-high-level-architecture)
4. [The 8 Main Modules Explained in Simple Terms](#4-the-8-main-modules-explained-in-simple-terms)
5. [Cool Engineering Details That Make It "Enterprise-Grade"](#5-cool-engineering-details-that-make-it-enterprise-grade)
6. [The 2-Minute Live Demo Script](#6-the-2-minute-live-demo-script)
7. [Glossary of Terms (Cheat Sheet)](#7-glossary-of-terms-cheat-sheet)

---

## 1. The 30-Second Elevator Pitch

> *"FinTrack is a modern, full-stack Personal Finance and Wealth Management platform built with Spring Boot, Java, and React. Unlike basic budgeting apps that just add and subtract numbers in spreadsheets, FinTrack operates like a real digital bank: it uses strict double-entry ledger accounting, guarantees precision down to four decimal places so no money is lost to rounding errors, calculates a personalized 0–100 Financial Health Score, and automatically generates official PDF bank statements."*

---

## 2. What Problem Does FinTrack Solve?

Most people manage their personal finances using Excel sheets or simple mobile apps. However, simple apps have major flaws:
1. **Rounding & Math Errors:** Computers use "floating point" numbers (`0.1 + 0.2 = 0.30000000000000004`). In finance, this causes missing cents over thousands of transactions. FinTrack solves this with exact `BigDecimal` financial math.
2. **Unbalanced Money Movements:** If you transfer $500 from Checking to Savings, amateur apps might deduct $500 from Checking, crash halfway through, and never credit Savings! FinTrack uses **atomic database transactions**: either both sides succeed, or neither happens.
3. **No Actionable Insights:** Most apps just show a list of numbers. FinTrack computes a **4-Pillar Financial Health Score (0–100)** that analyzes your debt, emergency savings, budget adherence, and savings rate to tell you exactly how to improve.

---

## 3. How the System Works (High-Level Architecture)

Think of FinTrack as a modern 3-tier building:

```
+-------------------------------------------------------------+
|                      1. THE FRONTEND                        |
|   React 18 + TypeScript + Tailwind CSS (Runs in Browser)    |
|   • Beautiful dark-mode dashboard                           |
|   • Interactive Cash Flow & Pie charts (Recharts)           |
|   • Modals to record expenses, create accounts, set budgets |
+-------------------------------------------------------------+
                              │
                              ▼  (REST API calls over HTTP with JWT tokens)
+-------------------------------------------------------------+
|                      2. THE BACKEND                         |
|         Java 21/25 + Spring Boot 3.3.3 (Web Server)         |
|   • Enforces security (Who is logged in?)                   |
|   • Enforces tenant isolation (User A cannot see User B)    |
|   • Double-entry ledger calculation engine                  |
|   • Nightly recurring scheduler & PDF/CSV generator         |
+-------------------------------------------------------------+
                              │
                              ▼  (SQL Queries via JPA & Hibernate)
+-------------------------------------------------------------+
|                      3. THE DATABASE                        |
|        PostgreSQL 16 (or In-Memory H2 for local mode)       |
|   • 13 tables tracking users, accounts, transactions,       |
|     budgets, goals, recurring schedules, and audit logs     |
+-------------------------------------------------------------+
```

### The Communication Flow
1. You click **"Record Transaction"** on the website.
2. The Frontend sends a secure message to the Backend: `POST /api/v1/transactions` with your details.
3. The Backend verifies your digital passport (your **JWT token**), ensures you own the account, subtracts the expense, and logs an immutable audit trail.
4. The Backend replies: *"Success! New balance is $4,850.00."*
5. The Frontend updates your dashboard cards and charts in real-time.

---

## 4. The 8 Main Modules Explained in Simple Terms

### 🔑 Module 1: Authentication & Security
- **What it does:** Allows users to register and log in safely.
- **How it works:** Passwords are never saved in plain text; they are encrypted using **BCrypt (strength 12)**. When you log in, the server gives your browser a **JWT (JSON Web Token)** — a digitally signed badge that lasts 15 minutes, plus a refresh token that lasts 7 days.

### 💳 Module 2: Accounts Management
- **What it does:** Tracks different places where your money lives.
- **Supported types:** Checking Accounts, Savings Accounts, Credit Cards, Cash Wallets, and Investments.
- **Key feature:** Each account tracks currency (`USD`, `EUR`, `INR`, etc.) and automatically updates its balance whenever a transaction occurs.

### 💸 Module 3: Transactions & The Double-Entry Ledger
- **What it does:** Records Income, Expenses, and Transfers.
- **Why it's special:**
  - When you record **Income** $\rightarrow$ Account balance increases (+).
  - When you record **Expense** $\rightarrow$ Account balance decreases (-).
  - When you record a **Transfer** $\rightarrow$ Account A is debited and Account B is credited atomically in the exact same millisecond.
  - If you **edit or delete** a past transaction, FinTrack automatically rolls back the old balance impact before applying the new one!

### 📊 Module 4: Category Budgets & Threshold Alerting
- **What it does:** Sets spending limits for categories (e.g., maximum $500/month on Groceries).
- **Smart Alerts:**
  - 🟢 **Under 80%:** Normal spending.
  - 🟡 **80% to 100%:** Warning alert triggered.
  - 🔴 **Over 100%:** Budget exceeded alert dispatched to notifications!

### 🎯 Module 5: Savings Goals & Direct Funding
- **What it does:** Helps you save for specific targets (e.g., "Emergency Fund", "New Car", "Vacation").
- **How it works:** You set a target amount and date. You can fund the goal directly from any of your accounts, which automatically debits the account and moves the goal's progress bar. When it reaches 100%, it awards a completion badge.

### 🔄 Module 6: Recurring Transactions Engine
- **What it does:** Automates recurring bills like Netflix, gym memberships, or monthly salaries.
- **How it works:** A background job wakes up every midnight, checks if any recurring payments are due today, posts them to your account, and advances the next due date to next month automatically.

### 📈 Module 7: Financial Analytics & Health Score (0–100)
- **What it does:** Analyzes your entire financial situation and gives you a single score out of 100.
- **The 4 Pillars:**
  1. **Savings Rate (Max 30 pts):** What percentage of your income do you keep?
  2. **Debt-to-Income (Max 25 pts):** Are credit cards taking up too much of your money?
  3. **Budget Adherence (Max 25 pts):** Do you stay within your monthly budget limits?
  4. **Emergency Fund (Max 20 pts):** Do you have enough cash to survive 3–6 months?
- It even gives you personalized written advice on how to improve!

### 📑 Module 8: Reports & Exports (CSV & PDF)
- **What it does:** Lets you download your data in official formats with one click:
  - **CSV Spreadsheet:** Clean table of all transactions for Excel.
  - **Bank Statement PDF:** An official multi-page statement with account cards, deposits, withdrawals, and formatted transaction history.
  - **Monthly Summary PDF:** Executive summary of your monthly income vs. expense performance.

---

## 5. Cool Engineering Details That Make It "Enterprise-Grade"

If you're explaining this project to a software engineer, interviewer, or technical manager, highlight these 5 points:

1. **Strict Multi-Tenant Isolation:**  
   Every database query filters by `userId` (`findByIdAndUserId`). Even if a malicious user tries to guess another account's ID, the server immediately denies access with a `404 Not Found`.

2. **Zero Floating-Point Representation:**  
   All money amounts use `BigDecimal` with 4 decimal places in database storage and 2 decimal places for API display (`Half-Up` rounding). No IEEE-754 floating-point inaccuracies exist anywhere in the code.

3. **JDK 21/25 Pure Java Architecture:**  
   Built without brittle bytecode manipulation libraries like Lombok. All builders, entities, and mappers are pure, standard Java, ensuring guaranteed compatibility with future Java releases.

4. **Comprehensive Test Suite (72 Tests Passing):**  
   The project includes 72 automated unit and WebMvc tests covering service math, double-entry transfers, JWT claims validation, and controller endpoints.

5. **Docker Containerization & CI/CD Ready:**  
   Includes a multi-stage `Dockerfile`, `docker-compose.yml`, and GitHub Actions automated build pipeline.

---

## 6. The 2-Minute Live Demo Script

Follow this script to demonstrate the project to anyone:

| Step | What to do | What to say |
| :--- | :--- | :--- |
| **1. Login** | Go to `http://localhost:5173`. Click **"⚡ Auto-fill Test Credentials"** and **"Sign In"**. | *"Notice how the app uses secure JWT authentication. It signs us in and immediately redirects to our dashboard."* |
| **2. Dashboard** | Point to the 4 KPI cards at the top (Net Worth, Total Assets, Liabilities, Savings Rate). | *"Here is the Executive Dashboard. It aggregates all accounts in real-time, showing total net worth and our monthly savings rate."* |
| **3. Health Score** | Point to the **Financial Health Score** circular score and breakdown bars. | *"FinTrack features a 4-pillar algorithmic Health Score that evaluates savings, debt, budgets, and emergency coverage out of 100."* |
| **4. Cash Flow** | Point to the green and red bar charts. | *"This chart tracks 6 months of historical income versus expenses using responsive SVG charts."* |
| **5. Add Expense** | Click **"+ Record Transaction"**. Select an account, choose **"Food & Dining"**, enter `$45.00`, and click **Record**. | *"Watch the double-entry ledger in action: recording this expense immediately deducts $45 from the account and recalculates the budget in real time."* |
| **6. Budgets** | Switch to the **"Budgets & Goals"** tab. | *"Here we can see our category budgets. As we spend, the bar changes from green to amber at 80%, and turns red if we exceed 100%."* |
| **7. PDF Export** | Switch to **"Reports & Exports"** and click **"Download PDF Statement"**. Open the downloaded PDF. | *"With one click, FinTrack compiles a publication-quality bank statement using OpenPDF."* |

---

## 7. Glossary of Terms (Cheat Sheet)

- **Frontend:** The visual website you click on (built with React, TypeScript, and Tailwind CSS).
- **Backend:** The server running in the background doing the math and security checks (built with Spring Boot and Java).
- **REST API:** The standard language of URLs and JSON messages used by the frontend to talk to the backend.
- **JWT (JSON Web Token):** A secure, digitally encrypted pass given to your browser upon login so you don't have to re-enter your password on every click.
- **Double-Entry Ledger:** An accounting principle where money doesn't appear out of nowhere — every debit has a corresponding credit.
- **Flyway:** A tool that version-controls database schema changes using numbered migration files (`V1`, `V2`, etc.).
- **H2 Database:** A lightweight in-memory database that runs inside Java, allowing the project to run on any computer without installing PostgreSQL.
