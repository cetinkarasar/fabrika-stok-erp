package com.erp.fabrika.dto;

import lombok.Data;

@Data
public class StockAdjustmentRequestDto {
    private Long productId;
    private Integer actualQuantity;
    private String reason;
}
