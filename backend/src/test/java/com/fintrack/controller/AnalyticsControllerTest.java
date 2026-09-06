package com.fintrack.controller;

import com.fintrack.dto.response.CashFlowMonthlyResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialHealthScoreResponse;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.exception.GlobalExceptionHandler;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("AnalyticsController WebMvc Endpoint Tests")
class AnalyticsControllerTest {

    @Mock
    private AnalyticsService analyticsService;

    private MockMvc mockMvc;
    private UserDetailsImpl userDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User testUser = User.builder()
                .email("analyst@fintrack.com")
                .fullName("Finance Analyst")
                .roles(Set.of(new Role(RoleType.ROLE_USER)))
                .build();
        testUser.setId(userId);
        userDetails = UserDetailsImpl.build(testUser);

        AnalyticsController controller = new AnalyticsController(analyticsService);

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
    }

    @Test
    @DisplayName("GET /api/v1/analytics/dashboard - Returns dashboard metrics")
    void getDashboardSummary_Success() throws Exception {
        DashboardSummaryResponse response = DashboardSummaryResponse.builder()
                .netWorth(BigDecimal.valueOf(25000.00))
                .totalAssets(BigDecimal.valueOf(30000.00))
                .totalLiabilities(BigDecimal.valueOf(5000.00))
                .currentMonthIncome(BigDecimal.valueOf(6000.00))
                .currentMonthExpenses(BigDecimal.valueOf(3500.00))
                .savingsRate(BigDecimal.valueOf(41.67))
                .build();

        when(analyticsService.getDashboardSummary(userId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/analytics/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.netWorth").value(25000.0))
                .andExpect(jsonPath("$.data.savingsRate").value(41.67));
    }

    @Test
    @DisplayName("GET /api/v1/analytics/cash-flow - Returns cash flow time series")
    void getCashFlowHistory_Success() throws Exception {
        CashFlowMonthlyResponse m1 = CashFlowMonthlyResponse.builder()
                .period("2026-09")
                .income(BigDecimal.valueOf(5000.00))
                .expense(BigDecimal.valueOf(3000.00))
                .netSavings(BigDecimal.valueOf(2000.00))
                .build();

        when(analyticsService.getCashFlowHistory(userId, 6)).thenReturn(List.of(m1));

        mockMvc.perform(get("/api/v1/analytics/cash-flow?months=6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].period").value("2026-09"))
                .andExpect(jsonPath("$.data[0].netSavings").value(2000.0));
    }

    @Test
    @DisplayName("GET /api/v1/analytics/health-score - Returns financial health score")
    void getFinancialHealthScore_Success() throws Exception {
        FinancialHealthScoreResponse score = FinancialHealthScoreResponse.builder()
                .overallScore(85)
                .rating("EXCELLENT")
                .savingsRateScore(25)
                .budgetAdherenceScore(20)
                .debtToAssetScore(20)
                .emergencyFundScore(20)
                .recommendations(List.of("Excellent financial habits!"))
                .build();

        when(analyticsService.getFinancialHealthScore(userId)).thenReturn(score);

        mockMvc.perform(get("/api/v1/analytics/health-score"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.overallScore").value(85))
                .andExpect(jsonPath("$.data.rating").value("EXCELLENT"));
    }
}
