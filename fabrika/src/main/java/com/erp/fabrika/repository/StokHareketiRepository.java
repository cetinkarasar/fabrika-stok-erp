package com.erp.fabrika.repository;

import com.erp.fabrika.entity.StokHareketi;
import java.util.Date;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Stok hareketi kayıtları için CRUD ve filtreli listeleme sorguları sağlar.
public interface StokHareketiRepository extends JpaRepository<StokHareketi, Long>, JpaSpecificationExecutor<StokHareketi> {

    long countByOnayBekleniyorTrue();

    long countByOnayBekleniyorTrueAndDepo_IdIn(Collection<Long> depoIds);

    @EntityGraph(attributePaths = {"urun", "depo"})
    List<StokHareketi> findByOlusturanUsernameOrderByTarihDesc(String olusturanUsername, Pageable pageable);

    // Depoya göre hareketleri tarihe göre yeniden eskiye sıralar.
    List<StokHareketi> findByDepo_IdOrderByTarihDesc(Long depoId);

    // Ürüne göre hareketleri tarihe göre yeniden eskiye sıralar.
    List<StokHareketi> findByUrun_IdOrderByTarihDesc(Long urunId);

    // Depo ve ürün birlikte filtrelenerek hareketleri tarihe göre azalan sırada döner.
    List<StokHareketi> findByDepo_IdAndUrun_IdOrderByTarihDesc(Long depoId, Long urunId);

    List<StokHareketi> findByTedarik_Id(Long tedarikId);

    @Query("""
            SELECT FUNCTION('date', s.tarih), s.hareketTipi, COALESCE(SUM(s.miktar), 0)
            FROM StokHareketi s
            WHERE s.tarih >= :fromInclusive
              AND s.hareketTipi IN ('GIRIS', 'CIKIS')
            GROUP BY FUNCTION('date', s.tarih), s.hareketTipi
            ORDER BY FUNCTION('date', s.tarih) ASC
            """)
    List<Object[]> aggregateDailyInOutSince(@Param("fromInclusive") Date fromInclusive);
}
