package com.erp.fabrika.repository;

import com.erp.fabrika.entity.Tedarik;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Tedarik kayıtları için CRUD ve depo/ürün filtreli sorgular sağlar.
public interface TedarikRepository extends JpaRepository<Tedarik, Long> {

    // Belirtilen depoya bağlı tedarik kayıtlarını listeler.
    List<Tedarik> findByDepo_Id(Long depoId);

    // Belirtilen ürüne bağlı tedarik kayıtlarını listeler.
    List<Tedarik> findByUrun_Id(Long urunId);

    // Hem depo hem ürün ile eşleşen tedarik kayıtlarını listeler.
    List<Tedarik> findByDepo_IdAndUrun_Id(Long depoId, Long urunId);
}
