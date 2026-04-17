package com.erp.fabrika.service;

import com.erp.fabrika.entity.AuditLog;
import com.erp.fabrika.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityType, Long entityId, String detail) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetail(detail);
        log.setCreatedAt(Instant.now());
        log.setActor(resolveActor());
        auditLogRepository.save(log);
    }

    private String resolveActor() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "system";
        }
        HttpServletRequest request = attributes.getRequest();
        String actor = request.getHeader("X-User");
        if (actor == null || actor.isBlank()) {
            return "anonymous";
        }
        return actor;
    }
}
