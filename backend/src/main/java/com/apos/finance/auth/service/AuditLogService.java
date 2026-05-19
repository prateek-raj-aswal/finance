package com.apos.finance.auth.service;

import com.apos.finance.auth.entity.AuditLog;
import com.apos.finance.auth.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void recordLogin(UUID userId, UUID workspaceId, String ipAddress) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .workspaceId(workspaceId)
                .eventType("LOGIN")
                .entityType("USER")
                .entityId(userId)
                .ipAddress(ipAddress)
                .createdAt(OffsetDateTime.now())
                .build();
        auditLogRepository.save(log);
    }
}
