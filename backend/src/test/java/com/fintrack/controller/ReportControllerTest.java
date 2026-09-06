package com.fintrack.controller;

import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.exception.GlobalExceptionHandler;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportController WebMvc Endpoint Tests")
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    private MockMvc mockMvc;
    private UserDetailsImpl userDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User testUser = User.builder()
                .email("exporter@fintrack.com")
                .fullName("Export User")
                .roles(Set.of(new Role(RoleType.ROLE_USER)))
                .build();
        testUser.setId(userId);
        userDetails = UserDetailsImpl.build(testUser);

        ReportController controller = new ReportController(reportService);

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
    @DisplayName("GET /api/v1/reports/transactions/csv - Streams CSV attachment")
    void exportTransactionsCsv_Success() throws Exception {
        byte[] csvData = "Transaction ID,Date (UTC),Account,Amount\n1,2026-09-05,Main,100.00".getBytes(StandardCharsets.UTF_8);
        when(reportService.exportTransactionsToCsv(eq(userId), any(), any(), any())).thenReturn(csvData);

        mockMvc.perform(get("/api/v1/reports/transactions/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "text/csv"))
                .andExpect(header().exists(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().bytes(csvData));
    }

    @Test
    @DisplayName("GET /api/v1/reports/statement/pdf - Streams PDF bank statement")
    void exportStatementPdf_Success() throws Exception {
        UUID accountId = UUID.randomUUID();
        byte[] pdfData = "%PDF-1.4 dummy statement content".getBytes(StandardCharsets.UTF_8);

        when(reportService.exportStatementToPdf(eq(userId), eq(accountId), any(), any())).thenReturn(pdfData);

        mockMvc.perform(get("/api/v1/reports/statement/pdf?accountId=" + accountId))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().exists(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().bytes(pdfData));
    }

    @Test
    @DisplayName("GET /api/v1/reports/monthly-summary/pdf - Streams PDF monthly summary report")
    void exportMonthlySummaryPdf_Success() throws Exception {
        byte[] pdfData = "%PDF-1.4 dummy monthly report content".getBytes(StandardCharsets.UTF_8);

        when(reportService.exportMonthlyReportToPdf(eq(userId), eq(9), eq(2026))).thenReturn(pdfData);

        mockMvc.perform(get("/api/v1/reports/monthly-summary/pdf?month=9&year=2026"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().exists(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().bytes(pdfData));
    }
}
