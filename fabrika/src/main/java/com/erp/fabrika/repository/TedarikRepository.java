package com.erp.fabrika.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.erp.fabrika.entity.Tedarik;

public interface TedarikRepository extends JpaRepository<Tedarik, Long> {
    // Tarihe göre tedarik kayıtlarını bulma gibi ek metotlar eklenebilir
}

