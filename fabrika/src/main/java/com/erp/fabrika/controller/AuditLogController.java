package com.erp.fabrika.controller;

import com.erp.fabrika.entity.AuditLog;
import com.erp.fabrika.service.AuditLogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    // Son audit kayıtlarını okumak için AuditLogService kullanır.
    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // HTTP GET: limit parametresiyle en yeni audit kayıtlarını listeler (varsayılan 50).
    @GetMapping
    public List<AuditLog> listRecent(@RequestParam(defaultValue = "50") int limit) {
        return auditLogService.listRecent(limit);
    }
}
