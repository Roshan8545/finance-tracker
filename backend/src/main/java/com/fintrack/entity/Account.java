package com.fintrack.entity;

import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AccountType;
import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Account Entity (Bank, Cash, Wallet, Credit Card, Investment) - Pure Java.
 */
@Entity
@Table(name = "accounts", indexes = {
        @Index(name = "idx_accounts_user_status", columnList = "user_id, status")
})
public class Account extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 30)
    private AccountType accountType;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "institution_name", length = 100)
    private String institutionName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    public Account() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private String name;
        private AccountType accountType;
        private BigDecimal currentBalance = BigDecimal.ZERO;
        private String currency = "USD";
        private String institutionName;
        private AccountStatus status = AccountStatus.ACTIVE;

        public Builder user(User user) { this.user = user; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder accountType(AccountType accountType) { this.accountType = accountType; return this; }
        public Builder currentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder institutionName(String institutionName) { this.institutionName = institutionName; return this; }
        public Builder status(AccountStatus status) { this.status = status; return this; }

        public Account build() {
            Account account = new Account();
            account.setUser(this.user);
            account.setName(this.name);
            account.setAccountType(this.accountType);
            account.setCurrentBalance(this.currentBalance != null ? this.currentBalance : BigDecimal.ZERO);
            account.setCurrency(this.currency != null ? this.currency : "USD");
            account.setInstitutionName(this.institutionName);
            account.setStatus(this.status != null ? this.status : AccountStatus.ACTIVE);
            return account;
        }
    }
}
