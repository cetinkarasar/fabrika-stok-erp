package com.erp.fabrika.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class StockMovementResponseDto {

    private Long id;
    private Instant movementAt;
    private Long productId;
    private String productBarcode;
    private String productName;
    private String movementType;
    private Integer quantity;
    private String sourceWarehouseName;
    private String targetWarehouseName;
    private Long createdByPersonnelId;
    private String createdByPersonnelName;
    private String createdByUsername;
    private String description;
}
