package com.erp.fabrika.repository;

import com.erp.fabrika.entity.Depo;
import org.springframework.data.jpa.repository.JpaRepository;

// Depo tablosu için Spring Data JPA CRUD ve sayfalama yetenekleri sağlar.
public interface DepoRepository extends JpaRepository<Depo, Long> {
}
