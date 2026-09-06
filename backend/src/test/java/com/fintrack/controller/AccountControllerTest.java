package com.fintrack.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintrack.dto.request.AccountRequest;
import com.fintrack.dto.response.AccountResponse;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.exception.GlobalExceptionHandler;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.AccountService;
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
@DisplayName("AccountController WebMvc Endpoint Tests")
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserDetailsImpl userDetails;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User testUser = User.builder()
                .email("david@fintrack.com")
                .fullName("David Miller")
                .roles(Set.of(new Role(RoleType.ROLE_USER)))
                .build();
        testUser.setId(userId);
        userDetails = UserDetailsImpl.build(testUser);

        AccountController controller = new AccountController(accountService);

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
    @DisplayName("POST /accounts - Successfully creates account")
    void createAccount_Success() throws Exception {
        AccountRequest request = AccountRequest.builder()
                .name("High Yield Savings")
                .accountType(AccountType.SAVINGS)
                .initialBalance(BigDecimal.valueOf(5000.00))
                .currency("USD")
                .institutionName("Ally Bank")
                .build();

        AccountResponse response = AccountResponse.builder()
                .id(UUID.randomUUID())
                .name("High Yield Savings")
                .accountType(AccountType.SAVINGS)
                .currentBalance(BigDecimal.valueOf(5000.00))
                .currency("USD")
                .institutionName("Ally Bank")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountService.createAccount(eq(userId), any(AccountRequest.class))).thenReturn(response);

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("High Yield Savings"))
                .andExpect(jsonPath("$.data.currentBalance").value(5000.0));
    }

    @Test
    @DisplayName("GET /accounts - Returns all user accounts")
    void getAllAccounts_Success() throws Exception {
        AccountResponse acc = AccountResponse.builder()
                .id(UUID.randomUUID())
                .name("Checking")
                .accountType(AccountType.BANK)
                .currentBalance(BigDecimal.valueOf(1200.00))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountService.getAllAccounts(userId)).thenReturn(List.of(acc));

        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Checking"));
    }

    @Test
    @DisplayName("GET /accounts/{id} - Returns account by ID")
    void getAccountById_Success() throws Exception {
        UUID accId = UUID.randomUUID();
        AccountResponse acc = AccountResponse.builder()
                .id(accId)
                .name("Wallet")
                .accountType(AccountType.CASH)
                .currentBalance(BigDecimal.valueOf(150.00))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountService.getAccountById(accId, userId)).thenReturn(acc);

        mockMvc.perform(get("/accounts/" + accId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Wallet"));
    }

    @Test
    @DisplayName("GET /accounts/{id} - Returns 404 when not found")
    void getAccountById_NotFound() throws Exception {
        UUID accId = UUID.randomUUID();
        when(accountService.getAccountById(accId, userId))
                .thenThrow(new ResourceNotFoundException("Account not found"));

        mockMvc.perform(get("/accounts/" + accId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
