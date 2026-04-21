package com.erp.fabrika.repository;

import com.erp.fabrika.entity.urun;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

// Urun tablosu için Spring Data JPA CRUD yetenekleri sağlar.
public interface UrunRepository extends JpaRepository<urun, Long> {

    boolean existsByBarkod(String barkod);

    @Query(
            "SELECT COUNT(u) FROM urun u WHERE u.mevcutStok IS NOT NULL AND u.minimumStok IS NOT NULL "
                    + "AND u.mevcutStok < u.minimumStok")
    long countBelowMinimumStock();

    @Query(
            "SELECT u.urunAdi FROM urun u WHERE u.mevcutStok IS NOT NULL AND u.minimumStok IS NOT NULL "
                    + "AND u.mevcutStok < u.minimumStok ORDER BY COALESCE(u.urunAdi, '') ASC")
    List<String> findUrunAdiBelowMinimumStock();
}
