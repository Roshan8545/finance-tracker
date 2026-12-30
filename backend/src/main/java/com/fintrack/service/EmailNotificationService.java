package com.fintrack.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Lightweight transactional email sender backed by Resend HTTP API.
 * Safe no-op when RESEND_API_KEY is not configured (adds zero extra runtime memory).
 */
@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final String resendApiKey;
    private final String fromAddress;
    private final HttpClient httpClient;

    public EmailNotificationService(
            @Value("${app.mail.resend-api-key:}") String resendApiKey,
            @Value("${app.mail.from:FinTrack <onboarding@resend.dev>}") String fromAddress) {
        this.resendApiKey = resendApiKey;
        this.fromAddress = fromAddress;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public boolean isConfigured() {
        return resendApiKey != null && !resendApiKey.isBlank();
    }

    public boolean sendEmail(String to, String subject, String htmlBody) {
        if (!isConfigured()) {
            log.info("Email skipped (RESEND_API_KEY not configured) -> to={}, subject={}", to, subject);
            return false;
        }
        try {
            String payload = String.format(
                    "{\"from\":\"%s\",\"to\":[\"%s\"],\"subject\":\"%s\",\"html\":\"%s\"}",
                    escapeJson(fromAddress),
                    escapeJson(to),
                    escapeJson(subject),
                    escapeJson(htmlBody)
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + resendApiKey.trim())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Email delivered via Resend -> to={}, subject={}", to, subject);
                return true;
            }
            log.warn("Resend email failed ({}): {}", response.statusCode(), response.body());
            return false;
        } catch (Exception e) {
            log.error("Failed sending email via Resend to {}", to, e);
            return false;
        }
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
