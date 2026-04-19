package com.erp.fabrika.dto;

import java.time.Instant;

public class StockMovementCreateRequestDto {

    private Long productId;
    private Long warehouseId;
    private String movementType;
    private Integer quantity;
    private String description;
    private Long personnelId;
    private Instant movementAt;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getPersonnelId() {
        return personnelId;
    }

    public void setPersonnelId(Long personnelId) {
        this.personnelId = personnelId;
    }

    public Instant getMovementAt() {
        return movementAt;
    }

    public void setMovementAt(Instant movementAt) {
        this.movementAt = movementAt;
    }
}
