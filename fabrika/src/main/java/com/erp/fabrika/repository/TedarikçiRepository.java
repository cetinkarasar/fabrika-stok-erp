package com.erp.fabrika.repository;

import com.erp.fabrika.entity.Tedarikçi;
import org.springframework.data.jpa.repository.JpaRepository;

// Tedarikci tablosu için Spring Data JPA CRUD yetenekleri sağlar.
public interface TedarikçiRepository extends JpaRepository<Tedarikçi, Long> {
}
