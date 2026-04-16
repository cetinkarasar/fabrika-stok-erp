package com.erp.fabrika.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.erp.fabrika.entity.Depo;

public interface DepoRepository extends JpaRepository<Depo, Long> {
    // Depo adına göre arama gibi ek metotlar eklenebilir
}
