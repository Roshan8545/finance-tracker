package com.fintrack.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.GlobalExceptionHandler;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.CsvImportService;
import com.fintrack.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionController WebMvc Endpoint Tests")
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;
    @Mock
    private CsvImportService csvImportService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDetailsImpl userDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User testUser = User.builder()
                .email("alex@fintrack.com")
                .passwordHash("hashed")
                .fullName("Alex Chen")
                .roles(Set.of(new Role(RoleType.ROLE_USER)))
                .build();
        testUser.setId(userId);
        userDetails = UserDetailsImpl.build(testUser);

        TransactionController controller = new TransactionController(transactionService, csvImportService);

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
                .setCustomArgumentResolvers(userResolver, new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("POST /transactions - Successfully records transaction")
    void createTransaction_Success() throws Exception {
        UUID accountId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        TransactionRequest request = TransactionRequest.builder()
                .accountId(accountId)
                .categoryId(categoryId)
                .amount(BigDecimal.valueOf(150.00))
                .type(TransactionType.EXPENSE)
                .description("Weekly Groceries")
                .transactionDate(Instant.now())
                .paymentMethod(PaymentMethod.DEBIT_CARD)
                .build();

        TransactionResponse response = TransactionResponse.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .accountName("Checking")
                .categoryId(categoryId)
                .categoryName("Groceries")
                .amount(BigDecimal.valueOf(150.00))
                .type(TransactionType.EXPENSE)
                .description("Weekly Groceries")
                .transactionDate(request.getTransactionDate())
                .paymentMethod(PaymentMethod.DEBIT_CARD)
                .build();

        when(transactionService.createTransaction(eq(userId), any(TransactionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.description").value("Weekly Groceries"))
                .andExpect(jsonPath("$.data.amount").value(150.0));
    }

    @Test
    @DisplayName("GET /transactions/{id} - Returns transaction details")
    void getTransactionById_Success() throws Exception {
        UUID txId = UUID.randomUUID();
        TransactionResponse response = TransactionResponse.builder()
                .id(txId)
                .amount(BigDecimal.valueOf(50.00))
                .type(TransactionType.EXPENSE)
                .description("Coffee")
                .build();

        when(transactionService.getTransactionById(txId, userId)).thenReturn(response);

        mockMvc.perform(get("/transactions/" + txId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.description").value("Coffee"));
    }

    @Test
    @DisplayName("GET /transactions/{id} - Returns 404 when transaction not found")
    void getTransactionById_NotFound() throws Exception {
        UUID txId = UUID.randomUUID();
        when(transactionService.getTransactionById(txId, userId))
                .thenThrow(new ResourceNotFoundException("Transaction not found"));

        mockMvc.perform(get("/transactions/" + txId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("DELETE /transactions/{id} - Successfully deletes transaction")
    void deleteTransaction_Success() throws Exception {
        UUID txId = UUID.randomUUID();

        mockMvc.perform(delete("/transactions/" + txId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Transaction deleted successfully"));
    }
}
