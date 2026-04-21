package com.erp.fabrika.controller;

import com.erp.fabrika.dto.StockMovementCreateRequestDto;
import com.erp.fabrika.dto.StockMovementResponseDto;
import com.erp.fabrika.dto.StockAdjustmentRequestDto;
import com.erp.fabrika.dto.TransferRequestDto;
import com.erp.fabrika.service.StockMovementService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @GetMapping("/stock-movements")
    public List<StockMovementResponseDto> listStockMovements(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String movementType,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String createdByUsername
    ) {
        return stockMovementService.search(startDate, endDate, movementType, warehouseId, productId, createdByUsername);
    }

    @PostMapping("/stock-movements")
    public StockMovementResponseDto createStockMovement(@RequestBody StockMovementCreateRequestDto body) {
        return stockMovementService.create(body);
    }

    @PostMapping("/stock-movements/adjustment")
    public StockMovementResponseDto adjustStock(@RequestBody StockAdjustmentRequestDto body) {
        return stockMovementService.adjustStock(body);
    }

    @PostMapping("/warehouse-transfers")
    public List<StockMovementResponseDto> transferStock(@RequestBody TransferRequestDto body) {
        return stockMovementService.transferStock(body);
    }
}
