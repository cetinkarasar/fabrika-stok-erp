package com.erp.fabrika.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Yonetici (ADMIN) dashboard ozeti. */
public class AdminDashboardDTO {

    private Double totalStockValue;
    private long lowStockWarningCount;
    /** Kritik stok altindaki urun adlari (ayni sira ile sayi ile uyumlu). */
    private List<String> lowStockProductNames = new ArrayList<>();
    private Map<String, Double> warehouseOccupancy = new LinkedHashMap<>();
    private List<AuditActivityDto> recentUserActions;

    public Double getTotalStockValue() {
        return totalStockValue;
    }

    public void setTotalStockValue(Double totalStockValue) {
        this.totalStockValue = totalStockValue;
    }

    public long getLowStockWarningCount() {
        return lowStockWarningCount;
    }

    public void setLowStockWarningCount(long lowStockWarningCount) {
        this.lowStockWarningCount = lowStockWarningCount;
    }

    public List<String> getLowStockProductNames() {
        return lowStockProductNames;
    }

    public void setLowStockProductNames(List<String> lowStockProductNames) {
        this.lowStockProductNames = lowStockProductNames != null ? lowStockProductNames : new ArrayList<>();
    }

    public Map<String, Double> getWarehouseOccupancy() {
        return warehouseOccupancy;
    }

    public void setWarehouseOccupancy(Map<String, Double> warehouseOccupancy) {
        this.warehouseOccupancy = warehouseOccupancy;
    }

    public List<AuditActivityDto> getRecentUserActions() {
        return recentUserActions;
    }

    public void setRecentUserActions(List<AuditActivityDto> recentUserActions) {
        this.recentUserActions = recentUserActions;
    }
}
