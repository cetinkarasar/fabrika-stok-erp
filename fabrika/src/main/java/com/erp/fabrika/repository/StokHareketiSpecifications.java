package com.erp.fabrika.repository;

import com.erp.fabrika.entity.StokHareketi;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class StokHareketiSpecifications {

    private StokHareketiSpecifications() {}

    public static Specification<StokHareketi> withGraphAndFilters(
            LocalDate startDate,
            LocalDate endDate,
            String movementType,
            Long warehouseId,
            Long productId,
            String createdByUsername
    ) {
        return (root, query, cb) -> {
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
            if (StringUtils.hasText(createdByUsername)) {
                predicates.add(cb.equal(cb.lower(root.get("olusturanUsername")), createdByUsername.trim().toLowerCase(Locale.ROOT)));
            }

            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String normalizeMovementTypeForDb(String movementType) {
        String v = movementType.trim().toUpperCase(Locale.ROOT);
        if ("IN".equals(v) || "GIRIS".equals(v) || "GİRİŞ".equals(v) || "GİRİS".equals(v)) {
            return "GIRIS";
        }
        if ("OUT".equals(v) || "CIKIS".equals(v) || "ÇIKIŞ".equals(v) || "ÇIKIS".equals(v)) {
            return "CIKIS";
        }
        if ("ADJUSTMENT".equals(v) || "SAYIM_DUZELTME".equals(v) || "SAYIM DÜZELTME".equals(v)
                || "SAYIM_DÜZELTME".equals(v) || "DUZELTME".equals(v) || "DÜZELTME".equals(v)) {
            return "SAYIM_DUZELTME";
        }
        if ("TRANSFER".equals(v) || "DUZELTME".equals(v) || "DÜZELTME".equals(v)) {
            return v.replace('Ü', 'U');
        }
        throw new IllegalArgumentException("Gecersiz movement type: " + movementType);
    }
}
