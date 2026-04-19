package com.erp.fabrika.repository;

import com.erp.fabrika.entity.StokHareketi;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

// Stok hareketi kayıtları için CRUD ve filtreli listeleme sorguları sağlar.
public interface StokHareketiRepository extends JpaRepository<StokHareketi, Long> {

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
}
