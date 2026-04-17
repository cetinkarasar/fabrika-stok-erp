package com.erp.fabrika.controller;

import com.erp.fabrika.dto.TedarikRequestDto;
import com.erp.fabrika.dto.TedarikResponseDto;
import com.erp.fabrika.service.TedarikService;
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
@RequestMapping("/tedarikler")
public class TedarikController {

    private final TedarikService tedarikService;

    // Tedarik ve stok etkileşimlerini TedarikService üzerinden sunar.
    public TedarikController(TedarikService tedarikService) {
        this.tedarikService = tedarikService;
    }

    // HTTP GET: isteğe bağlı depoId/urunId ile filtrelenmiş veya tüm tedarik listesini döner.
    @GetMapping
    public List<TedarikResponseDto> getAll(
            @RequestParam(required = false) Long depoId,
            @RequestParam(required = false) Long urunId
    ) {
        if (depoId != null && urunId != null) {
            return tedarikService.getByDepoIdAndUrunId(depoId, urunId);
        }
        if (depoId != null) {
            return tedarikService.getByDepoId(depoId);
        }
        if (urunId != null) {
            return tedarikService.getByUrunId(urunId);
        }
        return tedarikService.getAll();
    }

    // HTTP POST: tedarik oluşturur (stok artışı serviste uygulanır).
    @PostMapping
    public TedarikResponseDto create(@RequestBody TedarikRequestDto tedarik) {
        return tedarikService.create(tedarik);
    }

    // HTTP GET /{id}: tek tedarik DTO'sunu döner.
    @GetMapping("/{id}")
    public ResponseEntity<TedarikResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tedarikService.getById(id));
    }

    // HTTP PUT: tedarik günceller (stok farkı serviste hesaplanır).
    @PutMapping("/{id}")
    public ResponseEntity<TedarikResponseDto> update(@PathVariable Long id, @RequestBody TedarikRequestDto tedarik) {
        return ResponseEntity.ok(tedarikService.update(id, tedarik));
    }

    // HTTP DELETE: tedarik siler ve stok geri alınır; 204 No Content.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tedarikService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
