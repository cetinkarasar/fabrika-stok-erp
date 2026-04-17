package com.erp.fabrika.controller;

import com.erp.fabrika.dto.StokHareketiRequestDto;
import com.erp.fabrika.dto.StokHareketiResponseDto;
import com.erp.fabrika.service.StokHareketiService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stokhareketleri")
public class StokHareketiController {

    private final StokHareketiService stokHareketiService;

    // Stok hareketi işlemlerini StokHareketiService'e delege eder.
    public StokHareketiController(StokHareketiService stokHareketiService) {
        this.stokHareketiService = stokHareketiService;
    }

    // HTTP GET: isteğe bağlı depoId/urunId ile filtrelenmiş veya tüm hareket listesini döner.
    @GetMapping
    public List<StokHareketiResponseDto> getAll(
            @RequestParam(required = false) Long depoId,
            @RequestParam(required = false) Long urunId
    ) {
        if (depoId != null && urunId != null) {
            return stokHareketiService.getByDepoIdAndUrunId(depoId, urunId);
        }
        if (depoId != null) {
            return stokHareketiService.getByDepoId(depoId);
        }
        if (urunId != null) {
            return stokHareketiService.getByUrunId(urunId);
        }
        return stokHareketiService.getAll();
    }

    // HTTP POST: stok hareketi oluşturur ve stokları günceller.
    @PostMapping
    public StokHareketiResponseDto create(@RequestBody StokHareketiRequestDto hareket) {
        return stokHareketiService.create(hareket);
    }

    // HTTP GET /{id}: tek hareket kaydını DTO olarak döner.
    @GetMapping("/{id}")
    public ResponseEntity<StokHareketiResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(stokHareketiService.getById(id));
    }

    // HTTP PUT: hareketi günceller; stok farkı serviste uygulanır.
    @PutMapping("/{id}")
    public ResponseEntity<StokHareketiResponseDto> update(@PathVariable Long id, @RequestBody StokHareketiRequestDto hareket) {
        return ResponseEntity.ok(stokHareketiService.update(id, hareket));
    }

    // HTTP DELETE: hareketi siler ve stok etkisini geri alır; 204 No Content.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stokHareketiService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
