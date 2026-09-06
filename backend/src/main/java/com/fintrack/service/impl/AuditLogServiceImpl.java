package com.fintrack.service.impl;

import com.fintrack.entity.AuditLog;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AuditAction;
import com.fintrack.repository.AuditLogRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogServiceImpl.class);

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void log(User user, AuditAction action, String entityType, String entityId,
                    String details, String ipAddress, String userAgent, String status) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .status(status)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to persist audit log for action: {}", action, e);
        }
    }

    @Override
    @Transactional
    public void logAuthEvent(String email, AuditAction action, String details,
                             String ipAddress, String userAgent, boolean success) {
        try {
            User user = userRepository.findByEmail(email).orElse(null);
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .action(action)
                    .entityType("AUTH")
                    .entityId(email)
                    .details(details)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .status(success ? "SUCCESS" : "FAILURE")
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to persist auth audit log for email: {}", email, e);
        }
    }
}
