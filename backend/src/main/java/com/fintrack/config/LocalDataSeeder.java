package com.fintrack.config;

import com.fintrack.entity.Category;
import com.fintrack.entity.Role;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Data seeder for local in-memory profile.
 * Automatically bootstraps security roles and standard default categories when running locally with H2.
 */
@Component
@Profile("local")
public class LocalDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LocalDataSeeder.class);

    private final RoleRepository roleRepository;
    private final CategoryRepository categoryRepository;

    public LocalDataSeeder(RoleRepository roleRepository, CategoryRepository categoryRepository) {
        this.roleRepository = roleRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Bootstrapping security roles and default categories for 'local' profile...");

        // 1. Seed Roles
        for (RoleType roleType : RoleType.values()) {
            if (roleRepository.findByName(roleType).isEmpty()) {
                roleRepository.save(new Role(roleType));
                log.info("Seeded role: {}", roleType);
            }
        }

        // 2. Seed Default Categories
        if (categoryRepository.count() == 0) {
            List<Category> defaultCategories = List.of(
                    // Income
                    createSystemCategory("Salary", CategoryType.INCOME, "Briefcase", "#10B981"),
                    createSystemCategory("Freelance", CategoryType.INCOME, "Laptop", "#06B6D4"),
                    createSystemCategory("Investment Returns", CategoryType.INCOME, "TrendingUp", "#8B5CF6"),
                    createSystemCategory("Other Income", CategoryType.INCOME, "PlusCircle", "#64748B"),

                    // Expense
                    createSystemCategory("Housing & Rent", CategoryType.EXPENSE, "Home", "#EF4444"),
                    createSystemCategory("Groceries", CategoryType.EXPENSE, "ShoppingCart", "#F97316"),
                    createSystemCategory("Food & Dining", CategoryType.EXPENSE, "Utensils", "#F59E0B"),
                    createSystemCategory("Transportation", CategoryType.EXPENSE, "Car", "#3B82F6"),
                    createSystemCategory("Utilities & Bills", CategoryType.EXPENSE, "Zap", "#6366F1"),
                    createSystemCategory("Healthcare", CategoryType.EXPENSE, "HeartPulse", "#EC4899"),
                    createSystemCategory("Entertainment", CategoryType.EXPENSE, "Film", "#A855F7"),
                    createSystemCategory("Shopping", CategoryType.EXPENSE, "ShoppingBag", "#14B8A6"),
                    createSystemCategory("Education", CategoryType.EXPENSE, "GraduationCap", "#0EA5E9"),
                    createSystemCategory("Travel", CategoryType.EXPENSE, "Plane", "#F43F5E"),
                    createSystemCategory("Miscellaneous", CategoryType.EXPENSE, "Tag", "#64748B")
            );
            categoryRepository.saveAll(defaultCategories);
            log.info("Seeded {} default system categories.", defaultCategories.size());
        }

        log.info("Local environment initialization completed successfully!");
    }

    private Category createSystemCategory(String name, CategoryType type, String icon, String colorHex) {
        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setIcon(icon);
        category.setColorHex(colorHex);
        category.setSystemDefault(true);
        return category;
    }
}
