package com.erp.fabrika.repository;

import com.erp.fabrika.entity.AuditLog;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// Audit log tablosu için CRUD ve sıralı okuma sorguları sağlar.
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Oluşturulma zamanına göre azalan sırada, Pageable ile sınırlı audit kaydı listesi döner.
    List<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
