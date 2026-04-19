package com.erp.fabrika.repository;

import com.erp.fabrika.entity.Depo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Depo tablosu için Spring Data JPA CRUD ve sayfalama yetenekleri sağlar.
public interface DepoRepository extends JpaRepository<Depo, Long> {

    List<Depo> findBySorumlu_Id(Long personelId);

    @Query("SELECT d FROM Depo d LEFT JOIN FETCH d.sorumlu")
    List<Depo> findAllWithSorumlu();

    @Query("SELECT d FROM Depo d LEFT JOIN FETCH d.sorumlu WHERE d.id = :id")
    Optional<Depo> findByIdWithSorumlu(@Param("id") Long id);
}
