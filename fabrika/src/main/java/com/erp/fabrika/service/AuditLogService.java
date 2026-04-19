package com.erp.fabrika.service;

import com.erp.fabrika.entity.AuditLog;
import com.erp.fabrika.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // AuditLogRepository enjeksiyonu; veritabanına audit kaydı yazar ve okur.
    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Veritabanındaki en yeni audit kayıtlarını, limiti 1–500 arasında güvenli şekilde kısıtlayarak listeler.
    public List<AuditLog> listRecent(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 500);
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, safeLimit));
    }

    // Yeni bir audit satırı oluşturur; isteği yapan kullanıcıyı başlıktan (X-User) veya varsayılanlardan çözer ve kaydeder.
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

    // Oncelik: JWT ile giris yapan kullanici; sonra X-User; yoksa anonymous / system.
    private String resolveActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)
                && auth.getName() != null
                && !auth.getName().isBlank()
                && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        if (!(ra instanceof ServletRequestAttributes attributes)) {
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
