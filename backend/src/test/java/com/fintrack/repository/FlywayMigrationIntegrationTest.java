package com.fintrack.repository;

import com.fintrack.FinTrackIntegrationTestBase;
import com.fintrack.entity.enums.RoleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Flyway Schema & Repository Integration Tests")
class FlywayMigrationIntegrationTest extends FinTrackIntegrationTestBase {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("Flyway V4 should have seeded ROLE_USER and ROLE_ADMIN")
    void testRolesSeeded() {
        assertTrue(roleRepository.findByName(RoleType.ROLE_USER).isPresent());
        assertTrue(roleRepository.findByName(RoleType.ROLE_ADMIN).isPresent());
    }

    @Test
    @DisplayName("Flyway V4 should have seeded system-default income and expense categories")
    void testCategoriesSeeded() {
        var categories = categoryRepository.findAll();
        assertFalse(categories.isEmpty());
        assertTrue(categories.stream().anyMatch(c -> c.isSystemDefault() && "Salary".equals(c.getName())));
        assertTrue(categories.stream().anyMatch(c -> c.isSystemDefault() && "Food & Dining".equals(c.getName())));
    }
}
