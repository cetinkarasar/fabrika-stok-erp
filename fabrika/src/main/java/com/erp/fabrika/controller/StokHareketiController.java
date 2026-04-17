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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stokhareketleri")
public class StokHareketiController {

    private final StokHareketiService stokHareketiService;

    public StokHareketiController(StokHareketiService stokHareketiService) {
        this.stokHareketiService = stokHareketiService;
    }

    @GetMapping
    public List<StokHareketiResponseDto> getAll() {
        return stokHareketiService.getAll();
    }

    @PostMapping
    public StokHareketiResponseDto create(@RequestBody StokHareketiRequestDto hareket) {
        return stokHareketiService.create(hareket);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StokHareketiResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(stokHareketiService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StokHareketiResponseDto> update(@PathVariable Long id, @RequestBody StokHareketiRequestDto hareket) {
        return ResponseEntity.ok(stokHareketiService.update(id, hareket));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stokHareketiService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

