package com.erp.fabrika.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.erp.fabrika.entity.urun;

public interface UrunRepository extends JpaRepository<urun, Long> {
    // Örneğin kategoriye göre ürün bulma gibi ek metotlar eklenebilir
}

