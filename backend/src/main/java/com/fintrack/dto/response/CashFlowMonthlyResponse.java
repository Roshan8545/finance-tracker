package com.fintrack.dto.response;

import java.math.BigDecimal;

public class CashFlowMonthlyResponse {

    private String period; // e.g. "2026-09"
    private int year;
    private int month;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal netSavings;
    private BigDecimal savingsRate;

    public CashFlowMonthlyResponse() {
    }

    public CashFlowMonthlyResponse(String period, int year, int month, BigDecimal income,
                                   BigDecimal expense, BigDecimal netSavings, BigDecimal savingsRate) {
        this.period = period;
        this.year = year;
        this.month = month;
        this.income = income;
        this.expense = expense;
        this.netSavings = netSavings;
        this.savingsRate = savingsRate;
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public BigDecimal getIncome() { return income; }
    public void setIncome(BigDecimal income) { this.income = income; }

    public BigDecimal getExpense() { return expense; }
    public void setExpense(BigDecimal expense) { this.expense = expense; }

    public BigDecimal getNetSavings() { return netSavings; }
    public void setNetSavings(BigDecimal netSavings) { this.netSavings = netSavings; }

    public BigDecimal getSavingsRate() { return savingsRate; }
    public void setSavingsRate(BigDecimal savingsRate) { this.savingsRate = savingsRate; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String period;
        private int year;
        private int month;
        private BigDecimal income;
        private BigDecimal expense;
        private BigDecimal netSavings;
        private BigDecimal savingsRate;

        public Builder period(String period) { this.period = period; return this; }
        public Builder year(int year) { this.year = year; return this; }
        public Builder month(int month) { this.month = month; return this; }
        public Builder income(BigDecimal income) { this.income = income; return this; }
        public Builder expense(BigDecimal expense) { this.expense = expense; return this; }
        public Builder netSavings(BigDecimal netSavings) { this.netSavings = netSavings; return this; }
        public Builder savingsRate(BigDecimal savingsRate) { this.savingsRate = savingsRate; return this; }

        public CashFlowMonthlyResponse build() {
            return new CashFlowMonthlyResponse(period, year, month, income, expense, netSavings, savingsRate);
        }
    }
}
