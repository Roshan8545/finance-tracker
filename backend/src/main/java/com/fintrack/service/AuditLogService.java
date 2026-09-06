package com.fintrack.service;

import com.fintrack.entity.User;
import com.fintrack.entity.enums.AuditAction;

public interface AuditLogService {

    void log(User user, AuditAction action, String entityType, String entityId, String details, String ipAddress, String userAgent, String status);

    void logAuthEvent(String email, AuditAction action, String details, String ipAddress, String userAgent, boolean success);
}
