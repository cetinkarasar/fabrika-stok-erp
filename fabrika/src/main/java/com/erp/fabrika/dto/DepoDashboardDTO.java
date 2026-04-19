package com.erp.fabrika.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Depo sorumlusu dashboard ozeti. */
public class DepoDashboardDTO {

    private long pendingTasksCount;
    private List<StokHareketiDashboardItemDto> myRecentActions;
    private Map<String, Double> assignedWarehouseStatus = new LinkedHashMap<>();

    public long getPendingTasksCount() {
        return pendingTasksCount;
    }

    public void setPendingTasksCount(long pendingTasksCount) {
        this.pendingTasksCount = pendingTasksCount;
    }

    public List<StokHareketiDashboardItemDto> getMyRecentActions() {
        return myRecentActions;
    }

    public void setMyRecentActions(List<StokHareketiDashboardItemDto> myRecentActions) {
        this.myRecentActions = myRecentActions;
    }

    public Map<String, Double> getAssignedWarehouseStatus() {
        return assignedWarehouseStatus;
    }

    public void setAssignedWarehouseStatus(Map<String, Double> assignedWarehouseStatus) {
        this.assignedWarehouseStatus = assignedWarehouseStatus;
    }
}
