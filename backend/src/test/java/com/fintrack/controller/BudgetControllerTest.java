package com.fintrack.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.exception.GlobalExceptionHandler;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.BudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BudgetController WebMvc Endpoint Tests")
class BudgetControllerTest {

    @Mock
    private BudgetService budgetService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDetailsImpl userDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User testUser = User.builder()
                .email("budgeter@fintrack.com")
                .fullName("Budget Planner")
                .roles(Set.of(new Role(RoleType.ROLE_USER)))
                .build();
        testUser.setId(userId);
        userDetails = UserDetailsImpl.build(testUser);

        BudgetController controller = new BudgetController(budgetService);

        HandlerMethodArgumentResolver userResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.getParameterType().isAssignableFrom(UserDetailsImpl.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                          NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
                return userDetails;
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(userResolver)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("POST /api/v1/budgets - Creates budget successfully")
    void createBudget_Success() throws Exception {
        UUID categoryId = UUID.randomUUID();
        BudgetRequest request = BudgetRequest.builder()
                .categoryId(categoryId)
                .amount(BigDecimal.valueOf(400.00))
                .periodMonth(9)
                .periodYear(2026)
                .alertThresholdPercentage(80)
                .build();

        BudgetResponse response = BudgetResponse.builder()
                .id(UUID.randomUUID())
                .categoryId(categoryId)
                .categoryName("Entertainment")
                .budgetAmount(BigDecimal.valueOf(400.00))
                .spentAmount(BigDecimal.valueOf(100.00))
                .remainingAmount(BigDecimal.valueOf(300.00))
                .percentageUsed(BigDecimal.valueOf(25.00))
                .periodMonth(9)
                .periodYear(2026)
                .build();

        when(budgetService.createBudget(eq(userId), any(BudgetRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.budgetAmount").value(400.0))
                .andExpect(jsonPath("$.data.percentageUsed").value(25.0));
    }

    @Test
    @DisplayName("GET /api/v1/budgets - Returns list of budgets")
    void getBudgets_Success() throws Exception {
        BudgetResponse b = BudgetResponse.builder()
                .id(UUID.randomUUID())
                .categoryName("Dining")
                .budgetAmount(BigDecimal.valueOf(300.00))
                .spentAmount(BigDecimal.valueOf(50.00))
                .build();

        when(budgetService.getBudgets(userId, null, null)).thenReturn(List.of(b));

        mockMvc.perform(get("/api/v1/budgets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].categoryName").value("Dining"));
    }

    @Test
    @DisplayName("GET /api/v1/budgets/{id} - Returns 404 when budget not found")
    void getBudgetById_NotFound() throws Exception {
        UUID budgetId = UUID.randomUUID();
        when(budgetService.getBudgetById(userId, budgetId))
                .thenThrow(new ResourceNotFoundException("Budget not found"));

        mockMvc.perform(get("/api/v1/budgets/" + budgetId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
