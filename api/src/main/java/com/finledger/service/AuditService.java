package com.finledger.service;

import com.finledger.model.AuditLog;
import com.finledger.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entity, Long entityId, String details) {
        String username = getCurrentUsername();
        AuditLog entry = new AuditLog(username, action, entity, entityId, details);
        auditLogRepository.save(entry);
    }

    public void log(String username, String action, String entity, Long entityId, String details) {
        AuditLog entry = new AuditLog(username, action, entity, entityId, details);
        auditLogRepository.save(entry);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return "SYSTEM";
    }
}
