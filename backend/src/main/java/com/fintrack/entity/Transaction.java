package com.fintrack.entity;

import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Transaction Ledger Entity (Pure Java).
 */
@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_tx_user_date", columnList = "user_id, transaction_date DESC"),
        @Index(name = "idx_tx_user_category", columnList = "user_id, category_id"),
        @Index(name = "idx_tx_account", columnList = "account_id"),
        @Index(name = "idx_tx_user_type", columnList = "user_id, type")
})
public class Transaction extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_account_id")
    private Account targetAccount;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod = PaymentMethod.OTHER;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public Transaction() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Account getTargetAccount() { return targetAccount; }
    public void setTargetAccount(Account targetAccount) { this.targetAccount = targetAccount; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Instant transactionDate) { this.transactionDate = transactionDate; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private Account account;
        private Category category;
        private Account targetAccount;
        private BigDecimal amount;
        private TransactionType type;
        private String description;
        private Instant transactionDate;
        private PaymentMethod paymentMethod = PaymentMethod.OTHER;
        private String notes;

        public Builder user(User user) { this.user = user; return this; }
        public Builder account(Account account) { this.account = account; return this; }
        public Builder category(Category category) { this.category = category; return this; }
        public Builder targetAccount(Account targetAccount) { this.targetAccount = targetAccount; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder transactionDate(Instant transactionDate) { this.transactionDate = transactionDate; return this; }
        public Builder paymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public Transaction build() {
            Transaction tx = new Transaction();
            tx.setUser(this.user);
            tx.setAccount(this.account);
            tx.setCategory(this.category);
            tx.setTargetAccount(this.targetAccount);
            tx.setAmount(this.amount);
            tx.setType(this.type);
            tx.setDescription(this.description);
            tx.setTransactionDate(this.transactionDate);
            tx.setPaymentMethod(this.paymentMethod != null ? this.paymentMethod : PaymentMethod.OTHER);
            tx.setNotes(this.notes);
            return tx;
        }
    }
}
