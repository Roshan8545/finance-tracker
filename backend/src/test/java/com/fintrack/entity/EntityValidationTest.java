package com.fintrack.entity;

import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.TransactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Entity Domain Model Unit Tests")
class EntityValidationTest {

    @Test
    @DisplayName("Should instantiate User with default currency and timezone")
    void testUserDefaults() {
        User user = User.builder()
                .email("test@fintrack.local")
                .passwordHash("hashed-pw")
                .fullName("Jane Doe")
                .build();

        assertEquals("USD", user.getCurrency());
        assertEquals("UTC", user.getTimezone());
        assertTrue(user.isEnabled());
        assertFalse(user.isLocked());
    }

    @Test
    @DisplayName("Should instantiate Account with BigDecimal zero default balance")
    void testAccountDefaults() {
        User user = User.builder().email("user@fintrack.local").fullName("User").build();
        Account account = Account.builder()
                .user(user)
                .name("Checking Account")
                .accountType(AccountType.BANK)
                .build();

        assertEquals(BigDecimal.ZERO, account.getCurrentBalance());
        assertEquals("USD", account.getCurrency());
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    @DisplayName("Should build Category and Transaction with appropriate associations")
    void testTransactionAssociation() {
        User user = User.builder().email("user@fintrack.local").fullName("User").build();
        Account account = Account.builder().user(user).name("Main").accountType(AccountType.CASH).build();
        Category category = Category.builder().user(user).name("Groceries").type(CategoryType.EXPENSE).build();

        Transaction tx = Transaction.builder()
                .user(user)
                .account(account)
                .category(category)
                .amount(new BigDecimal("150.7500"))
                .type(TransactionType.EXPENSE)
                .description("Supermarket trip")
                .transactionDate(Instant.now())
                .build();

        assertNotNull(tx.getUser());
        assertNotNull(tx.getAccount());
        assertNotNull(tx.getCategory());
        assertEquals(new BigDecimal("150.7500"), tx.getAmount());
        assertEquals(TransactionType.EXPENSE, tx.getType());
    }

    @Test
    @DisplayName("RefreshToken should accurately evaluate expiration")
    void testRefreshTokenExpiry() {
        RefreshToken validToken = RefreshToken.builder()
                .tokenHash("hash123")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        assertFalse(validToken.isExpired());

        RefreshToken expiredToken = RefreshToken.builder()
                .tokenHash("hash456")
                .expiresAt(Instant.now().minusSeconds(10))
                .build();

        assertTrue(expiredToken.isExpired());
    }
}
