package com.fintrack.service.impl;

import com.fintrack.dto.request.LoginRequest;
import com.fintrack.dto.request.PasswordChangeRequest;
import com.fintrack.dto.request.RefreshTokenRequest;
import com.fintrack.dto.request.RegisterRequest;
import com.fintrack.dto.response.AuthResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.RefreshToken;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.AuditAction;
import com.fintrack.entity.enums.RoleType;
import com.fintrack.exception.EmailAlreadyExistsException;
import com.fintrack.exception.FinTrackException;
import com.fintrack.exception.InvalidTokenException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.RefreshTokenRepository;
import com.fintrack.repository.RoleRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.security.JwtTokenProvider;
import com.fintrack.service.AuditLogService;
import com.fintrack.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditLogService auditLogService;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request, String ipAddress, String userAgent) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase().trim())) {
            auditLogService.logAuthEvent(request.getEmail(), AuditAction.CREATE_ACCOUNT, "Email already exists", ipAddress, userAgent, false);
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(RoleType.ROLE_USER)));

        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone())
                .currency(request.getCurrency() != null ? request.getCurrency().toUpperCase() : "USD")
                .country(request.getCountry())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .roles(Collections.singleton(userRole))
                .build();

        User savedUser = userRepository.saveAndFlush(user);

        // Seed initial default Cash wallet account for user convenience
        Account defaultAccount = Account.builder()
                .user(savedUser)
                .name("Cash Wallet")
                .accountType(AccountType.CASH)
                .currentBalance(BigDecimal.ZERO)
                .currency(savedUser.getCurrency())
                .institutionName("Cash on Hand")
                .status(AccountStatus.ACTIVE)
                .build();
        accountRepository.save(defaultAccount);

        List<String> roles = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toList());

        String accessToken = jwtTokenProvider.generateAccessToken(savedUser.getId(), savedUser.getEmail(), roles);
        String rawRefreshToken = createRefreshToken(savedUser);

        auditLogService.log(savedUser, AuditAction.CREATE_ACCOUNT, "USER", savedUser.getId().toString(), "User registration successful", ipAddress, userAgent, "SUCCESS");

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
                .user(new AuthResponse.UserSummary(savedUser.getId(), savedUser.getEmail(), savedUser.getFullName(), savedUser.getCurrency(), roles))
                .build();
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress, String userAgent) {
        String email = request.getEmail().toLowerCase().trim();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roles);
            String rawRefreshToken = createRefreshToken(user);

            auditLogService.log(user, AuditAction.LOGIN_SUCCESS, "USER", user.getId().toString(), "User logged in successfully", ipAddress, userAgent, "SUCCESS");

            return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
                .user(new AuthResponse.UserSummary(user.getId(), user.getEmail(), user.getFullName(), user.getCurrency(), roles))
                .build();

        } catch (BadCredentialsException e) {
            auditLogService.logAuthEvent(email, AuditAction.LOGIN_FAILURE, "Invalid credentials provided", ipAddress, userAgent, false);
            throw e;
        }
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request, String ipAddress, String userAgent) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));

        if (token.isRevoked() || token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new InvalidTokenException("Refresh token is expired or revoked. Please log in again.");
        }

        User user = token.getUser();
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toList());

        // Rotate refresh token
        refreshTokenRepository.delete(token);
        String newRefreshToken = createRefreshToken(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roles);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
                .user(new AuthResponse.UserSummary(user.getId(), user.getEmail(), user.getFullName(), user.getCurrency(), roles))
                .build();
    }

    @Override
    @Transactional
    public void logout(UUID userId, String refreshToken, String ipAddress, String userAgent) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByTokenHash(refreshToken).ifPresent(refreshTokenRepository::delete);
        } else {
            refreshTokenRepository.deleteByUserId(userId);
        }

        auditLogService.log(user, AuditAction.LOGOUT, "USER", userId.toString(), "User logged out", ipAddress, userAgent, "SUCCESS");
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, PasswordChangeRequest request, String ipAddress, String userAgent) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            auditLogService.log(user, AuditAction.PASSWORD_CHANGE, "USER", userId.toString(), "Incorrect current password", ipAddress, userAgent, "FAILURE");
            throw new BadCredentialsException("Current password does not match");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Invalidate all active sessions upon password change
        refreshTokenRepository.deleteByUserId(userId);

        auditLogService.log(user, AuditAction.PASSWORD_CHANGE, "USER", userId.toString(), "Password changed successfully", ipAddress, userAgent, "SUCCESS");
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email, String ipAddress, String userAgent) {
        // Safe implementation: avoid user enumeration by not revealing if email exists
        userRepository.findByEmail(email.toLowerCase().trim()).ifPresent(user -> {
            auditLogService.log(user, AuditAction.PASSWORD_CHANGE, "USER", user.getId().toString(), "Password reset requested", ipAddress, userAgent, "PENDING");
            // In a production mail integration, an activation/reset token email is dispatched here
        });
    }

    private String createRefreshToken(User user) {
        String tokenString = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        RefreshToken token = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenString)
                .expiresAt(Instant.now().plusMillis(jwtTokenProvider.getJwtRefreshExpirationMs()))
                .revoked(false)
                .build();

        refreshTokenRepository.save(token);
        return tokenString;
    }
}
