package com.erp.fabrika.repository;

import com.erp.fabrika.entity.DepoUrunStok;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Depo başına ürün miktarı (depo_urun_stok) için özel sorgular ve CRUD sağlar.
public interface DepoUrunStokRepository extends JpaRepository<DepoUrunStok, Long> {

    // Aynı depo ve ürün için tek stok satırını döndürür (yoksa boş Optional).
    Optional<DepoUrunStok> findByDepoIdAndUrunId(Long depoId, Long urunId);

    // Bir depodaki tüm ürün stok satırlarını ürün id sırasına göre listeler.
    List<DepoUrunStok> findByDepo_IdOrderByUrun_Id(Long depoId);

    // Depoya bağlı depo-ürün stok satırı sayısını döner (silme öncesi kontrol için).
    long countByDepo_Id(Long depoId);
}
