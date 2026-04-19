package com.erp.fabrika.repository;

import com.erp.fabrika.entity.StokHareketi;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class StokHareketiSpecifications {

    private StokHareketiSpecifications() {}

    public static Specification<StokHareketi> withGraphAndFilters(
            LocalDate startDate,
            LocalDate endDate,
            String movementType,
            Long warehouseId,
            Long productId
    ) {
        return (root, query, cb) -> {
            // Join fetch kullanilmiyor: filtre + sort ile bazi Hibernate surumlerinde cift join/alias
            // sorunlari olabiliyor. Okuma @Transactional(readOnly) altinda lazy yukleme ile guvenli.

            List<Predicate> predicates = new ArrayList<>();

            if (startDate != null) {
                Date from = Date.from(startDate.atStartOfDay(ZoneOffset.UTC).toInstant());
                predicates.add(cb.greaterThanOrEqualTo(root.get("tarih"), from));
            }
            if (endDate != null) {
                Date endExclusive = Date.from(endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());
                predicates.add(cb.lessThan(root.get("tarih"), endExclusive));
            }
            if (StringUtils.hasText(movementType)) {
                predicates.add(cb.equal(root.get("hareketTipi"), normalizeMovementTypeForDb(movementType.trim())));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("depo").get("id"), warehouseId));
            }
            if (productId != null) {
                predicates.add(cb.equal(root.get("urun").get("id"), productId));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String normalizeMovementTypeForDb(String movementType) {
        String v = movementType.toUpperCase();
        if ("IN".equals(v) || "GIRIS".equals(v) || "GİRİS".equals(v)) {
            return "GIRIS";
        }
        if ("OUT".equals(v) || "CIKIS".equals(v) || "ÇIKIŞ".equals(v)) {
            return "CIKIS";
        }
        throw new IllegalArgumentException("Gecersiz movement type: " + movementType);
    }
}
