package com.erp.fabrika.repository;

import com.erp.fabrika.entity.DepoUrunStok;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepoUrunStokRepository extends JpaRepository<DepoUrunStok, Long> {
    Optional<DepoUrunStok> findByDepoIdAndUrunId(Long depoId, Long urunId);
}
