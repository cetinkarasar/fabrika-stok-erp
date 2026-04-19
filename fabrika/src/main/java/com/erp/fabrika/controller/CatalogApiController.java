package com.erp.fabrika.controller;

import com.erp.fabrika.dto.ProductOptionDto;
import com.erp.fabrika.dto.WarehouseOptionDto;
import com.erp.fabrika.service.DepoService;
import com.erp.fabrika.service.UrunService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogApiController {

    private final UrunService urunService;
    private final DepoService depoService;

    public CatalogApiController(UrunService urunService, DepoService depoService) {
        this.urunService = urunService;
        this.depoService = depoService;
    }

    @GetMapping("/products")
    public List<ProductOptionDto> listProducts() {
        return urunService.listProductOptions();
    }

    @GetMapping("/warehouses")
    public List<WarehouseOptionDto> listWarehouses() {
        return depoService.listWarehouseOptions();
    }
}
