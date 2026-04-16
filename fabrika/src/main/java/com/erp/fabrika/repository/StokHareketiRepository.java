package com.erp.fabrika.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.erp.fabrika.entity.StokHareketi;

public interface StokHareketiRepository extends JpaRepository<StokHareketi, Long> {
    // Hareket tipine göre (Giriş/Çıkış) sorgular eklenebilir
}

