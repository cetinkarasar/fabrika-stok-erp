package com.erp.fabrika.dto;

import java.time.Instant;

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
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getMovementAt() {
        return movementAt;
    }

    public void setMovementAt(Instant movementAt) {
        this.movementAt = movementAt;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductBarcode() {
        return productBarcode;
    }

    public void setProductBarcode(String productBarcode) {
        this.productBarcode = productBarcode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getSourceWarehouseName() {
        return sourceWarehouseName;
    }

    public void setSourceWarehouseName(String sourceWarehouseName) {
        this.sourceWarehouseName = sourceWarehouseName;
    }

    public String getTargetWarehouseName() {
        return targetWarehouseName;
    }

    public void setTargetWarehouseName(String targetWarehouseName) {
        this.targetWarehouseName = targetWarehouseName;
    }

    public Long getCreatedByPersonnelId() {
        return createdByPersonnelId;
    }

    public void setCreatedByPersonnelId(Long createdByPersonnelId) {
        this.createdByPersonnelId = createdByPersonnelId;
    }

    public String getCreatedByPersonnelName() {
        return createdByPersonnelName;
    }

    public void setCreatedByPersonnelName(String createdByPersonnelName) {
        this.createdByPersonnelName = createdByPersonnelName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
