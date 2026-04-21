package com.erp.fabrika.event;

import java.time.Instant;
import lombok.Getter;

@Getter
public class CriticalStockDetectedEvent {
    private final Long productId;
    private final Long warehouseId;
    private final Integer currentQuantity;
    private final Integer minimumQuantity;
    private final String triggeredBy;
    private final Instant detectedAt;

    public CriticalStockDetectedEvent(
            Long productId,
            Long warehouseId,
            Integer currentQuantity,
            Integer minimumQuantity,
            String triggeredBy,
            Instant detectedAt
    ) {
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.currentQuantity = currentQuantity;
        this.minimumQuantity = minimumQuantity;
        this.triggeredBy = triggeredBy;
        this.detectedAt = detectedAt;
    }
}
