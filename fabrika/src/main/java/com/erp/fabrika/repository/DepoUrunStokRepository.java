package com.erp.fabrika.repository;

import com.erp.fabrika.entity.DepoUrunStok;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Depo başına ürün miktarı (depo_urun_stok) için özel sorgular ve CRUD sağlar.
public interface DepoUrunStokRepository extends JpaRepository<DepoUrunStok, Long> {

    // Depo.sorumlu LAZY oldugundan JSON yazarken LazyInitializationException olmamasi icin iliskileri tek sorguda yukler.
    @Query(
            "SELECT DISTINCT d FROM DepoUrunStok d "
                    + "JOIN FETCH d.depo dep JOIN FETCH dep.sorumlu JOIN FETCH d.urun "
                    + "WHERE d.depo.id = :depoId AND d.urun.id = :urunId"
    )
    Optional<DepoUrunStok> findByDepoIdAndUrunId(@Param("depoId") Long depoId, @Param("urunId") Long urunId);

    @Query(
            "SELECT DISTINCT d FROM DepoUrunStok d "
                    + "JOIN FETCH d.depo dep JOIN FETCH dep.sorumlu JOIN FETCH d.urun "
                    + "WHERE d.depo.id = :depoId ORDER BY d.urun.id"
    )
    List<DepoUrunStok> findByDepo_IdOrderByUrun_Id(@Param("depoId") Long depoId);

    // Depoya bağlı depo-ürün stok satırı sayısını döner (silme öncesi kontrol için).
    long countByDepo_Id(Long depoId);

    @Query("SELECT COALESCE(SUM(d.miktar), 0) FROM DepoUrunStok d WHERE d.depo.id = :depoId")
    long sumMiktarByDepo_Id(@Param("depoId") Long depoId);

    /** Tum depolarda: urun.birim_fiyat * depo_urun_stok.miktar toplami (depoda stok yoksa satir yoktur). */
    @Query(
            "SELECT COALESCE(SUM(COALESCE(d.urun.birimFiyat, 0) * COALESCE(d.miktar, 0)), 0) FROM DepoUrunStok d")
    Double sumTotalStockValueInDepots();
}
