package com.erp.fabrika.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.erp.fabrika.entity.Tedarikçi;

public interface TedarikçiRepository extends JpaRepository<Tedarikçi, Long> {
    // Özel sorgular gerekiyorsa buraya eklenebilir
}

