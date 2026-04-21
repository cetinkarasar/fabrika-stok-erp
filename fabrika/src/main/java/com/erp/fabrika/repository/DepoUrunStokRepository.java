package com.erp.fabrika.repository;

import com.erp.fabrika.entity.DepoUrunStok;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Depo başına ürün miktarı (depo_urun_stok) için özel sorgular ve CRUD sağlar.
public interface DepoUrunStokRepository extends JpaRepository<DepoUrunStok, Long> {

    // Aynı depo ve ürün için tek stok satırını döndürür (yoksa boş Optional).
    @Query("SELECT d FROM DepoUrunStok d WHERE d.depo.id = :depoId AND d.urun.id = :urunId")
    Optional<DepoUrunStok> findByDepoIdAndUrunId(@Param("depoId") Long depoId, @Param("urunId") Long urunId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DepoUrunStok d WHERE d.depo.id = :depoId AND d.urun.id = :urunId")
    Optional<DepoUrunStok> findByDepoIdAndUrunIdForUpdate(@Param("depoId") Long depoId, @Param("urunId") Long urunId);

    // Bir depodaki tüm ürün stok satırlarını ürün id sırasına göre listeler.
    List<DepoUrunStok> findByDepo_IdOrderByUrun_Id(Long depoId);

    List<DepoUrunStok> findByDepo_IdIn(List<Long> depoIds);

    // Depoya bağlı depo-ürün stok satırı sayısını döner (silme öncesi kontrol için).
    long countByDepo_Id(Long depoId);

    @Query("SELECT COALESCE(SUM(d.miktar), 0) FROM DepoUrunStok d WHERE d.depo.id = :depoId")
    long sumMiktarByDepo_Id(@Param("depoId") Long depoId);

    /** Tum depolarda: urun.birim_fiyat * depo_urun_stok.miktar toplami (depoda stok yoksa satir yoktur). */
    @Query(
            "SELECT COALESCE(SUM(COALESCE(d.urun.birimFiyat, 0) * COALESCE(d.miktar, 0)), 0) FROM DepoUrunStok d")
    Double sumTotalStockValueInDepots();
}
