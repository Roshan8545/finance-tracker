package com.fintrack.dto.request;

import com.fintrack.entity.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class AccountRequest {

    @NotBlank(message = "Account name is required")
    @Size(min = 1, max = 100, message = "Account name must be between 1 and 100 characters")
    private String name;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    private BigDecimal initialBalance = BigDecimal.ZERO;

    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid 3-letter ISO-4217 code (e.g. USD, INR, EUR)")
    private String currency = "USD";

    @Size(max = 100, message = "Institution name must not exceed 100 characters")
    private String institutionName;

    public AccountRequest() {
    }

    public AccountRequest(String name, AccountType accountType, BigDecimal initialBalance, String currency, String institutionName) {
        this.name = name;
        this.accountType = accountType;
        this.initialBalance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        this.currency = currency != null ? currency : "USD";
        this.institutionName = institutionName;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private AccountType accountType;
        private BigDecimal initialBalance = BigDecimal.ZERO;
        private String currency = "USD";
        private String institutionName;

        public Builder name(String name) { this.name = name; return this; }
        public Builder accountType(AccountType accountType) { this.accountType = accountType; return this; }
        public Builder initialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder institutionName(String institutionName) { this.institutionName = institutionName; return this; }

        public AccountRequest build() {
            return new AccountRequest(name, accountType, initialBalance, currency, institutionName);
        }
    }
}
