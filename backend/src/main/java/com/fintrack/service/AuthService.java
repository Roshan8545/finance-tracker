package com.fintrack.service;

import com.fintrack.dto.request.LoginRequest;
import com.fintrack.dto.request.PasswordChangeRequest;
import com.fintrack.dto.request.RefreshTokenRequest;
import com.fintrack.dto.request.RegisterRequest;
import com.fintrack.dto.response.AuthResponse;

import java.util.UUID;

public interface AuthService {

    AuthResponse register(RegisterRequest request, String ipAddress, String userAgent);

    AuthResponse login(LoginRequest request, String ipAddress, String userAgent);

    AuthResponse refreshToken(RefreshTokenRequest request, String ipAddress, String userAgent);

    void logout(UUID userId, String refreshToken, String ipAddress, String userAgent);

    void changePassword(UUID userId, PasswordChangeRequest request, String ipAddress, String userAgent);

    void requestPasswordReset(String email, String ipAddress, String userAgent);
}
