package com.erp.fabrika.repository;

import com.erp.fabrika.entity.urun;
import org.springframework.data.jpa.repository.JpaRepository;

// Urun tablosu için Spring Data JPA CRUD yetenekleri sağlar.
public interface UrunRepository extends JpaRepository<urun, Long> {
}
